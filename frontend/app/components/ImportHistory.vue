<script setup lang="ts">
import type { ImportOperation, ImportStatus, Page } from '~/types/api'

// The import history: an ordinary user sees own imports, an administrator those of every user.
// The server tells that the history changed (an IMPORT change event) but not how, since another
// user may not see the operation; the page shown is then asked for again, and its new and
// changed rows stay lit until the pointer or the focus comes to them, as on the other boards.
const selectedId = defineModel<number | null>('selected', { default: null })

const { api, download } = useApi()
const { isAdmin, isMine } = useSession()
const SIZES = [5, 10, 20, 50]

interface Column {
  label: string
  /** The sort parameter of the server; the column is not sortable without it. */
  sort?: string
  numeric?: boolean
  mono?: boolean
  clip?: boolean
  fill?: boolean
  value: (operation: ImportOperation) => string
}

const STATUS: Record<ImportStatus, string> = {
  IN_PROGRESS: 'In progress',
  SUCCEEDED: 'Succeeded',
  FAILED: 'Failed',
}

const columns = computed<Column[]>(() => [
  { label: 'ID', sort: 'id', mono: true, value: op => String(op.id) },
  { label: 'Status', sort: 'status', value: op => STATUS[op.status] },
  { label: 'File', sort: 'fileName', clip: true, value: op => op.fileName ?? '—' },
  ...(isAdmin.value ? [{ label: 'User', sort: 'user.username', clip: true, value: (op: ImportOperation) => op.user.username }] : []),
  { label: 'Started', sort: 'startedAt', value: op => formatShortDateTime(op.startedAt) },
  { label: 'Took', numeric: true, mono: true, value: op => duration(op) },
  { label: 'Added', sort: 'addedCount', numeric: true, mono: true, value: op => (op.addedCount === null ? '—' : String(op.addedCount)) },
  { label: 'Error', clip: true, fill: true, value: op => op.error ?? '—' },
])

/** "0.12 s"; empty while the import runs. */
function duration(op: ImportOperation): string {
  if (!op.finishedAt) {
    return '—'
  }
  const ms = new Date(op.finishedAt).getTime() - new Date(op.startedAt).getTime()
  return ms < 1000 ? `${(ms / 1000).toFixed(2)} s` : `${(ms / 1000).toFixed(1)} s`
}

const query = reactive({ page: 0, size: 10, sort: 'id', order: 'desc' as 'asc' | 'desc' })
const data = ref<Page<ImportOperation>>()
const failure = ref('')
let requests = 0

// Rows changed a moment ago, as on the other boards.
const marks = ref(new Map<number, { kind: 'created' | 'updated', cells: Set<string> }>())

async function load({ live = false } = {}) {
  const request = ++requests
  try {
    const page = await api<Page<ImportOperation>>('/api/imports', { query: { ...query }, fresh: true })
    if (request !== requests) {
      return
    }
    if (live && data.value) {
      markChanges(data.value.content, page.content)
    }
    else {
      marks.value = new Map()
    }
    data.value = page
    failure.value = ''
    if (page.content.length === 0 && page.page > 0) {
      query.page = Math.max(page.totalPages - 1, 0)
    }
  }
  catch (e) {
    if (request === requests) {
      failure.value = (e as ApiError).message
    }
  }
}

function markChanges(before: ImportOperation[], after: ImportOperation[]) {
  const next = new Map(marks.value)
  for (const row of after) {
    const old = before.find(item => item.id === row.id)
    if (!old) {
      next.set(row.id, { kind: 'created', cells: new Set() })
      continue
    }
    // An import is recorded when it starts and finished a moment later: a row that has just
    // appeared stays a new one, with nothing in it marked as changed.
    if (next.get(row.id)?.kind === 'created') {
      continue
    }
    const cells = columns.value.filter(column => column.value(old) !== column.value(row)).map(column => column.label)
    if (cells.length > 0) {
      const mark = next.get(row.id)
      next.set(row.id, { kind: 'updated', cells: new Set([...(mark?.cells ?? []), ...cells]) })
    }
  }
  marks.value = next
}

watch(query, () => load(), { immediate: true })
onImportChange(() => load({ live: true }))

function noticed(id: number) {
  if (marks.value.has(id)) {
    const next = new Map(marks.value)
    next.delete(id)
    marks.value = next
  }
}

function toggleSort(sort: string) {
  if (query.sort === sort) {
    query.order = query.order === 'asc' ? 'desc' : 'asc'
  }
  else {
    query.sort = sort
    query.order = sort === 'id' || sort === 'startedAt' ? 'desc' : 'asc'
  }
  query.page = 0
}

// The chosen operation, shown in the pass; without a choice, the first row. One that is not on
// the page, e.g. the import just made, is asked for by its ID.
const loose = ref<ImportOperation | null>(null)
const shownId = computed(() => selectedId.value ?? data.value?.content[0]?.id ?? null)
const shown = computed(() => data.value?.content.find(op => op.id === shownId.value)
  ?? (loose.value?.id === shownId.value ? loose.value : null))

watch([shownId, data], async ([id]) => {
  if (id === null || data.value?.content.some(op => op.id === id) || loose.value?.id === id) {
    return
  }
  try {
    loose.value = await api<ImportOperation>(`/api/imports/${id}`, { fresh: true })
  }
  catch {
    loose.value = null
  }
})

// A change of the history may change the operation shown outside the page as well.
onImportChange(() => {
  const id = loose.value?.id
  if (id !== undefined) {
    api<ImportOperation>(`/api/imports/${id}`, { fresh: true }).then((op) => {
      loose.value = op
    }).catch(() => {})
  }
})

// The file of an import is saved with its objects, so only a succeeded import has one.
const downloadFailure = ref<{ id: number, message: string } | null>(null)

async function downloadFile(op: ImportOperation) {
  downloadFailure.value = null
  try {
    await download(`/api/imports/${op.id}/file`, op.fileName ?? `import-${op.id}`)
  }
  catch (e) {
    selectedId.value = op.id
    downloadFailure.value = { id: op.id, message: (e as ApiError).message }
  }
}

function onRowClick(op: ImportOperation, event: MouseEvent) {
  if ((event.target as HTMLElement).closest('a, button') || window.getSelection()?.toString()) {
    return
  }
  selectedId.value = op.id
}

const firstShown = computed(() => (data.value ? data.value.page * data.value.size + 1 : 0))
const lastShown = computed(() => (data.value ? data.value.page * data.value.size + data.value.content.length : 0))

defineExpose({ reload: () => load({ live: true }) })
</script>

<template>
  <section
    class="history"
    aria-labelledby="history-title"
  >
    <header class="history__head">
      <h2 id="history-title">
        History
        <span
          v-if="data"
          class="page-head__count"
        >{{ data.totalElements }} {{ data.totalElements === 1 ? 'import' : 'imports' }}</span>
      </h2>
      <p class="muted">
        {{ isAdmin ? 'The imports of every user: you are an administrator.' : 'Your imports. An administrator sees those of every user.' }}
      </p>
    </header>

    <div class="board-layout">
      <div class="board">
        <div class="board__scroll">
          <table class="table">
            <thead>
              <tr>
                <th
                  v-for="column in columns"
                  :key="column.label"
                  scope="col"
                  :class="{ num: column.numeric, fill: column.fill }"
                  :aria-sort="column.sort && query.sort === column.sort ? (query.order === 'asc' ? 'ascending' : 'descending') : undefined"
                >
                  <button
                    v-if="column.sort"
                    class="sort"
                    :class="{ 'is-active': query.sort === column.sort }"
                    @click="toggleSort(column.sort!)"
                  >
                    {{ column.label }}
                    <AppIcon :name="query.sort !== column.sort ? 'sort' : query.order === 'asc' ? 'sort-asc' : 'sort-desc'" />
                  </button>
                  <template v-else>
                    {{ column.label }}
                  </template>
                </th>
              </tr>
            </thead>
            <tbody v-if="!data && !failure">
              <tr
                v-for="n in 4"
                :key="n"
                class="skeleton"
                aria-hidden="true"
              >
                <td
                  v-for="column in columns"
                  :key="column.label"
                >
                  <span />
                </td>
              </tr>
            </tbody>
            <TransitionGroup
              v-else
              tag="tbody"
              name="row"
            >
              <tr
                v-for="op in data?.content ?? []"
                :key="op.id"
                :class="[marks.has(op.id) && `is-${marks.get(op.id)!.kind}`, { 'is-selected': op.id === shownId }]"
                @click="onRowClick(op, $event)"
                @pointerenter="noticed(op.id)"
                @focusin="noticed(op.id)"
              >
                <td
                  v-for="column in columns"
                  :key="column.label"
                  :class="{
                    num: column.numeric,
                    mono: column.mono,
                    clip: column.clip,
                    fill: column.fill,
                    'is-changed': marks.get(op.id)?.cells.has(column.label),
                  }"
                  :title="column.clip ? column.value(op) : undefined"
                  :data-label="column.label"
                >
                  <button
                    v-if="column.label === 'ID'"
                    class="row-select"
                    :aria-current="op.id === shownId ? 'true' : undefined"
                    :aria-label="`Show import #${op.id}`"
                    @click="selectedId = op.id"
                  >
                    {{ op.id }}
                  </button>
                  <button
                    v-else-if="column.label === 'File' && op.fileAvailable"
                    class="link link--inline"
                    :aria-label="`Download the file of import #${op.id}: ${column.value(op)}`"
                    title="Download the file"
                    @click="downloadFile(op)"
                  >
                    {{ column.value(op) }}
                  </button>
                  <span
                    v-else-if="column.label === 'Status'"
                    class="status"
                    :class="`status--${op.status.toLowerCase()}`"
                  >{{ column.value(op) }}</span>
                  <template v-else>
                    {{ column.value(op) }}<span
                      v-if="column.label === 'User' && isMine(op.user)"
                      class="tag tag--quiet"
                    >you</span>
                  </template>
                </td>
              </tr>
            </TransitionGroup>
          </table>
        </div>

        <p
          v-if="failure"
          class="board__state board__state--error"
          role="alert"
        >
          <AppIcon name="error" />
          {{ failure }}.
          <button
            class="link"
            @click="load()"
          >
            Try again
          </button>
        </p>
        <div
          v-else-if="data && data.totalElements === 0"
          class="board__state"
        >
          <p>No imports yet.</p>
          <p class="muted">
            Every import is recorded here, the refused ones too. The file of a succeeded one can be downloaded.
          </p>
        </div>

        <nav
          v-if="data && data.totalElements > 0"
          class="pager"
          aria-label="Pages of the history"
        >
          <p
            class="pager__status"
            aria-live="polite"
          >
            Page {{ data.page + 1 }} of {{ Math.max(data.totalPages, 1) }}
            <span class="muted">· rows {{ firstShown }}–{{ lastShown }} of {{ data.totalElements }}</span>
          </p>
          <label class="pager__size">
            <span class="muted">Rows per page</span>
            <select
              v-model.number="query.size"
              class="input"
              @change="query.page = 0"
            >
              <option
                v-for="size in SIZES"
                :key="size"
              >
                {{ size }}
              </option>
            </select>
          </label>
          <div class="pager__buttons">
            <button
              class="button"
              :disabled="query.page === 0"
              @click="query.page--"
            >
              <AppIcon name="chevron-left" />
              Previous
            </button>
            <button
              class="button"
              :disabled="query.page + 1 >= data.totalPages"
              @click="query.page++"
            >
              Next
              <AppIcon name="chevron-right" />
            </button>
          </div>
        </nav>
      </div>

      <aside
        v-if="shown"
        class="board-layout__pass"
        :aria-label="`Import #${shown.id}`"
      >
        <article class="pass">
          <header class="pass__head">
            <div class="pass__who">
              <h2 class="pass__name">
                <span class="pass__num">#{{ shown.id }}</span>{{ ' ' }}<span class="pass__title-text">Import</span>
              </h2>
              <p class="pass__owner">
                By {{ isMine(shown.user) ? 'you' : shown.user.username }}
              </p>
            </div>
            <div
              v-if="shown.fileAvailable"
              class="pass__actions"
            >
              <button
                class="button"
                @click="downloadFile(shown)"
              >
                <AppIcon name="download" />
                Download file
              </button>
            </div>
          </header>
          <p
            v-if="downloadFailure && downloadFailure.id === shown.id"
            class="pass__error"
            role="alert"
          >
            The file could not be downloaded: {{ downloadFailure.message }}.
          </p>
          <section class="pass__segment pass__segment--own">
            <h3 class="pass__title">
              Import
            </h3>
            <dl class="pairs pairs--strip">
              <div>
                <dt>Status</dt>
                <dd
                  class="status"
                  :class="`status--${shown.status.toLowerCase()}`"
                >
                  {{ STATUS[shown.status] }}
                </dd>
              </div>
              <div>
                <dt>Added</dt>
                <dd class="mono">
                  {{ shown.addedCount ?? '—' }}
                </dd>
              </div>
              <div>
                <dt>Took</dt>
                <dd class="mono">
                  {{ duration(shown) }}
                </dd>
              </div>
            </dl>
          </section>
          <section class="pass__segment">
            <h3 class="pass__title">
              File
            </h3>
            <dl class="pairs">
              <div class="pair--long">
                <dt>Name</dt>
                <dd class="mono">
                  {{ shown.fileName ?? '—' }}
                </dd>
              </div>
              <div>
                <dt>Started</dt>
                <dd>{{ formatDateTime(shown.startedAt) }}</dd>
              </div>
              <div>
                <dt>Finished</dt>
                <dd>{{ shown.finishedAt ? formatDateTime(shown.finishedAt) : 'Still running' }}</dd>
              </div>
            </dl>
          </section>
          <section
            v-if="shown.error"
            class="pass__segment"
          >
            <h3 class="pass__title">
              Why it failed
            </h3>
            <p class="pass__error multiline">
              {{ shown.error }}
            </p>
          </section>
        </article>
      </aside>
    </div>
  </section>
</template>
