<script setup lang="ts">
import type { CacheRegionStatistics, CacheStatistics } from '~/types/api'

// The second-level (L2) JPA cache: its counters by region, the switch of the statistics logging
// and the last lines of that log. While the page is open, it asks the server again every second,
// so a request made in another window shows up here: a counter that grew turns amber, and a new
// log line arrives green, until the pointer or the focus comes to it.
useHead({ title: 'Cache · Labworks' })

const REFRESH_MS = 1000
const FIELDS = ['hits', 'misses', 'puts', 'entries'] as const
type Field = typeof FIELDS[number]

const { api } = useApi()
const { isAdmin } = useSession()

const stats = ref<CacheStatistics | null>(null)
const failure = ref('')
const refreshedAt = ref<Date | null>(null)

// What changed since the last look: the changed counters of each region, and the new log lines.
const changed = ref(new Map<string, Set<Field>>())
const freshLines = ref(new Set<number>())

function apply(next: CacheStatistics) {
  const previous = stats.value
  if (previous) {
    const marks = new Map(changed.value)
    for (const region of [...next.regions, totalOf(next)]) {
      const before = [...previous.regions, totalOf(previous)].find(item => item.name === region.name)
      const fields = new Set(marks.get(region.name))
      for (const field of FIELDS) {
        if (!before || before[field] !== region[field]) {
          fields.add(field)
        }
      }
      if (fields.size > 0) {
        marks.set(region.name, fields)
      }
    }
    changed.value = marks

    const known = new Set(previous.log.map(line => line.id))
    const fresh = new Set([...freshLines.value].filter(id => next.log.some(line => line.id === id)))
    next.log.filter(line => !known.has(line.id)).forEach(line => fresh.add(line.id))
    freshLines.value = fresh
  }
  stats.value = next
  refreshedAt.value = new Date()
}

/** The total row: the server counts hits, misses and puts, the entries are summed here. */
function totalOf(data: CacheStatistics): CacheRegionStatistics {
  const counted = data.regions.filter(region => region.entries !== null)
  return {
    ...data.total,
    name: 'Total',
    entries: counted.length > 0 ? counted.reduce((sum, region) => sum + region.entries!, 0) : null,
  }
}

const total = computed(() => (stats.value ? totalOf(stats.value) : null))

function isChanged(region: string, field: Field): boolean {
  return changed.value.get(region)?.has(field) ?? false
}

function noticeRegion(region: string) {
  if (changed.value.has(region)) {
    const marks = new Map(changed.value)
    marks.delete(region)
    changed.value = marks
  }
}

function noticeLine(id: number) {
  if (freshLines.value.has(id)) {
    const fresh = new Set(freshLines.value)
    fresh.delete(id)
    freshLines.value = fresh
  }
}

function hitRatio(region: CacheRegionStatistics): string {
  const reads = region.hits + region.misses
  return reads === 0 ? '—' : `${(region.hits / reads * 100).toFixed(1)}%`
}

function count(value: number | null): string {
  return value === null ? '—' : String(value)
}

async function refresh() {
  try {
    apply(await api<CacheStatistics>('/api/cache/statistics', { fresh: true }))
    failure.value = ''
  }
  catch (e) {
    failure.value = sentence((e as ApiError).message)
  }
}

// Asked again every second while the page is open and visible; a hidden tab does not ask.
let timer: ReturnType<typeof setTimeout> | undefined
let open = true

function schedule() {
  clearTimeout(timer)
  if (open) {
    timer = setTimeout(async () => {
      if (!document.hidden) {
        await refresh()
      }
      schedule()
    }, REFRESH_MS)
  }
}

function onVisibility() {
  if (!document.hidden) {
    refresh().then(schedule)
  }
}

onMounted(async () => {
  if (!isAdmin.value) {
    return
  }
  await refresh()
  schedule()
  document.addEventListener('visibilitychange', onVisibility)
})

onBeforeUnmount(() => {
  open = false
  clearTimeout(timer)
  document.removeEventListener('visibilitychange', onVisibility)
})

const switching = ref(false)
const switchError = ref('')
const switchedAt = ref<Date | null>(null)

async function setLogging(enabled: boolean) {
  switching.value = true
  switchError.value = ''
  try {
    apply(await api<CacheStatistics>('/api/cache/statistics/logging', { method: 'PUT', body: { enabled } }))
    switchedAt.value = new Date()
  }
  catch (e) {
    switchError.value = sentence((e as ApiError).message)
  }
  finally {
    switching.value = false
  }
}

const resetting = ref(false)
const resetError = ref('')
const resetAt = ref<Date | null>(null)

async function reset() {
  resetting.value = true
  resetError.value = ''
  try {
    await api('/api/cache/statistics', { method: 'DELETE' })
    resetAt.value = new Date()
    await refresh()
  }
  catch (e) {
    resetError.value = sentence((e as ApiError).message)
  }
  finally {
    resetting.value = false
  }
}
</script>

<template>
  <section class="cache">
    <header class="page-head">
      <h1>
        Cache
        <span
          v-if="stats"
          class="page-head__count"
        >{{ stats.regions.length }} {{ stats.regions.length === 1 ? 'region' : 'regions' }}</span>
      </h1>
      <p
        v-if="isAdmin"
        class="cache__refresh"
        :class="{ 'cache__refresh--failed': failure }"
        aria-live="polite"
      >
        <template v-if="failure">
          <AppIcon name="error" />
          <span>Could not refresh: {{ failure }} Trying again every second.</span>
        </template>
        <template v-else-if="refreshedAt">
          Refreshed every second · <span class="mono">{{ formatPreciseTime(refreshedAt) }}</span>
        </template>
      </p>
    </header>

    <div
      v-if="!isAdmin"
      class="board__state"
    >
      <p>Only an administrator can see the cache.</p>
      <p class="muted">
        The statistics of the second-level cache and its logging are managed by an administrator.
      </p>
    </div>

    <template v-else>
      <div class="operations">
        <section
          class="operation"
          aria-labelledby="cache-logging"
        >
          <div class="operation__about">
            <h2 id="cache-logging">
              Statistics logging
            </h2>
            <p class="muted">
              While it is on, the hits, misses and puts of the second-level cache are counted,
              and every request that uses the cache writes them to the server log and to the log below.
            </p>
          </div>
          <div class="operation__controls">
            <button
              class="button"
              :disabled="!stats || switching"
              @click="setLogging(!stats?.loggingEnabled)"
            >
              {{ stats?.loggingEnabled ? 'Turn off' : 'Turn on' }}
            </button>
          </div>
          <div
            class="result"
            :class="{ 'result--empty': !stats && !switchError }"
          >
            <p
              v-if="switchError"
              class="result__error"
              role="alert"
            >
              <AppIcon name="error" />
              {{ switchError }}
            </p>
            <p
              v-else-if="!stats"
              class="result__empty"
            >
              {{ failure ? 'The state of the logging is unknown.' : 'Loading…' }}
            </p>
            <template v-else>
              <p
                class="result__value"
                aria-live="polite"
              >
                {{ stats.loggingEnabled ? 'On' : 'Off' }}
              </p>
              <p class="muted">
                {{ stats.loggingEnabled
                  ? 'The counters grow, and requests that use the cache are logged.'
                  : 'The counters stand still, and nothing is logged.' }}
              </p>
              <p
                v-if="switchedAt"
                class="result__time"
              >
                Turned {{ stats.loggingEnabled ? 'on' : 'off' }} at {{ formatPreciseTime(switchedAt) }}
              </p>
            </template>
          </div>
        </section>

        <section
          class="operation"
          aria-labelledby="cache-reset"
        >
          <div class="operation__about">
            <h2 id="cache-reset">
              Reset counters
            </h2>
            <p class="muted">
              Sets every counter to zero and clears the log below. The cached objects stay in the cache.
            </p>
          </div>
          <div class="operation__controls">
            <button
              class="button"
              :disabled="!stats || resetting"
              @click="reset"
            >
              Reset
            </button>
          </div>
          <div
            class="result"
            :class="{ 'result--empty': !resetAt && !resetError }"
          >
            <p
              v-if="resetError"
              class="result__error"
              role="alert"
            >
              <AppIcon name="error" />
              {{ resetError }}
            </p>
            <p
              v-else-if="!resetAt"
              class="result__empty"
            >
              The counters run from the start of the server or the last reset.
            </p>
            <template v-else>
              <p class="result__value">
                Counters reset
              </p>
              <p class="muted">
                The counters and the log started over from zero.
              </p>
              <p class="result__time">
                Reset at {{ formatPreciseTime(resetAt) }}
              </p>
            </template>
          </div>
        </section>
      </div>

      <div class="cache__boards">
        <section aria-labelledby="cache-regions">
          <header class="board-head">
            <h2 id="cache-regions">
              Regions
            </h2>
            <p class="muted">
              One region for each cached entity. The hit ratio is hits out of all reads.
            </p>
          </header>
          <div
            class="board__scroll"
            tabindex="0"
            aria-label="Cache regions"
            @focusin="changed = new Map()"
          >
            <table class="table table--static">
              <thead>
                <tr>
                  <th scope="col">
                    Region
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Hits
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Misses
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Puts
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Hit ratio
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Entries
                  </th>
                </tr>
              </thead>
              <tbody v-if="!stats">
                <tr
                  v-for="n in 6"
                  :key="n"
                  class="skeleton"
                  aria-hidden="true"
                >
                  <td
                    v-for="m in 6"
                    :key="m"
                  >
                    <span />
                  </td>
                </tr>
              </tbody>
              <tbody v-else>
                <tr
                  v-for="region in stats.regions"
                  :key="region.name"
                  :class="{ 'is-updated': changed.has(region.name) }"
                  @pointerenter="noticeRegion(region.name)"
                >
                  <td data-label="Region">
                    {{ region.name }}
                  </td>
                  <td
                    v-for="field in (['hits', 'misses', 'puts'] as const)"
                    :key="field"
                    class="num mono"
                    :class="{ 'is-changed': isChanged(region.name, field) }"
                    :data-label="formatEnum(field)"
                  >
                    {{ region[field] }}
                  </td>
                  <td
                    class="num mono"
                    data-label="Hit ratio"
                  >
                    {{ hitRatio(region) }}
                  </td>
                  <td
                    class="num mono"
                    :class="{ 'is-changed': isChanged(region.name, 'entries') }"
                    data-label="Entries"
                  >
                    {{ count(region.entries) }}
                  </td>
                </tr>
              </tbody>
              <tfoot v-if="total">
                <tr
                  :class="{ 'is-updated': changed.has(total.name) }"
                  @pointerenter="noticeRegion(total.name)"
                >
                  <td data-label="Region">
                    Total
                  </td>
                  <td
                    v-for="field in (['hits', 'misses', 'puts'] as const)"
                    :key="field"
                    class="num mono"
                    :class="{ 'is-changed': isChanged(total.name, field) }"
                    :data-label="formatEnum(field)"
                  >
                    {{ total[field] }}
                  </td>
                  <td
                    class="num mono"
                    data-label="Hit ratio"
                  >
                    {{ hitRatio(total) }}
                  </td>
                  <td
                    class="num mono"
                    :class="{ 'is-changed': isChanged(total.name, 'entries') }"
                    data-label="Entries"
                  >
                    {{ count(total.entries) }}
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        </section>

        <section aria-labelledby="cache-log">
          <header class="board-head">
            <h2 id="cache-log">
              Recent log
              <span
                v-if="stats"
                class="page-head__count"
              >{{ stats.log.length }} {{ stats.log.length === 1 ? 'line' : 'lines' }} · keeps the last 50</span>
            </h2>
            <p class="muted">
              The requests that used the cache, newest first.
            </p>
          </header>
          <div
            v-if="stats && stats.log.length === 0"
            class="board__state cache__empty"
          >
            <p>{{ stats.loggingEnabled ? 'No request has used the cache yet.' : 'Nothing is logged while the logging is off.' }}</p>
            <p class="muted">
              {{ stats.loggingEnabled
                ? 'Open a labwork or a person in another window: the first read is a miss and a put, the next one a hit.'
                : 'Turn the logging on, then open or change some objects in another window.' }}
            </p>
          </div>
          <div
            v-else
            class="board__scroll"
            tabindex="0"
            aria-label="Recent log"
            @focusin="freshLines = new Set()"
          >
            <table class="table table--static">
              <thead>
                <tr>
                  <th scope="col">
                    Time
                  </th>
                  <th scope="col">
                    Request
                  </th>
                  <th
                    scope="col"
                    class="fill"
                  >
                    Handler
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Hits
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Misses
                  </th>
                  <th
                    scope="col"
                    class="num"
                  >
                    Puts
                  </th>
                </tr>
              </thead>
              <tbody v-if="!stats">
                <tr
                  v-for="n in 4"
                  :key="n"
                  class="skeleton"
                  aria-hidden="true"
                >
                  <td
                    v-for="m in 6"
                    :key="m"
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
                  v-for="line in stats.log"
                  :key="line.id"
                  :class="{ 'is-created': freshLines.has(line.id) }"
                  @pointerenter="noticeLine(line.id)"
                >
                  <td
                    class="mono"
                    data-label="Time"
                  >
                    {{ formatPreciseTime(new Date(line.at)) }}
                  </td>
                  <td
                    class="mono"
                    data-label="Request"
                  >
                    {{ line.request ?? '—' }}
                  </td>
                  <td
                    class="mono fill clip"
                    :title="line.handler"
                    data-label="Handler"
                  >
                    {{ line.handler }}
                  </td>
                  <td
                    v-for="field in (['hits', 'misses', 'puts'] as const)"
                    :key="field"
                    class="num mono"
                    :data-label="formatEnum(field)"
                  >
                    {{ line[field] }}
                  </td>
                </tr>
              </TransitionGroup>
            </table>
          </div>
        </section>
      </div>
    </template>
  </section>
</template>
