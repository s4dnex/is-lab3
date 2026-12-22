<script setup lang="ts">
// The frame of every page: the menu, the state of the live connection, the signed-in user and
// the notices. The notices about changes are made by the store (useLiveStore), which applies the
// changes.
const route = useRoute()
const { connected, lastSync } = useLiveStatus()
const { user, isAdmin, signOut } = useSession()
const signingOut = ref(false)

async function leave() {
  signingOut.value = true
  try {
    await signOut()
  }
  finally {
    signingOut.value = false
  }
}
const { toasts, dismiss } = useToasts()
const TOAST_ICONS = { created: 'plus', updated: 'pencil', deleted: 'trash' } as const

// The cache tab is for administrators only: the server refuses its statistics to everyone else.
const links = computed(() => [
  { to: '/', label: 'Labworks' },
  { to: '/coordinates', label: 'Coordinates' },
  { to: '/disciplines', label: 'Disciplines' },
  { to: '/persons', label: 'Persons' },
  { to: '/locations', label: 'Locations' },
  { to: '/operations', label: 'Operations' },
  { to: '/imports', label: 'Imports' },
  ...(isAdmin.value ? [{ to: '/cache', label: 'Cache' }] : []),
])

function isActive(to: string): boolean {
  return to === '/' ? route.path === '/' || route.path.startsWith('/labworks') : route.path.startsWith(to)
}

// On a narrow screen the tab strip scrolls: the tab of the open page is kept in view, clear of
// the fade at the right edge.
const nav = useTemplateRef<HTMLElement>('nav')

function revealActiveTab() {
  const strip = nav.value
  const tab = strip?.querySelector<HTMLElement>('.is-active')
  if (!strip || !tab) {
    return
  }
  const box = strip.getBoundingClientRect()
  const place = tab.getBoundingClientRect()
  if (place.right > box.right - 32) {
    strip.scrollLeft += place.right - box.right + 32
  }
  else if (place.left < box.left) {
    strip.scrollLeft -= box.left - place.left
  }
}

// The tabs that fit change with the width of the window, so the open one is brought back into view
// on a resize too.
onMounted(() => {
  revealActiveTab()
  window.addEventListener('resize', revealActiveTab)
})
onBeforeUnmount(() => window.removeEventListener('resize', revealActiveTab))
watch(() => route.path, () => nextTick(revealActiveTab))
</script>

<template>
  <div class="shell">
    <header class="topbar">
      <nav
        ref="nav"
        class="topbar__nav"
        aria-label="Sections"
      >
        <NuxtLink
          v-for="link in links"
          :key="link.to"
          :to="link.to"
          class="topbar__link"
          :class="{ 'is-active': isActive(link.to) }"
          :aria-current="isActive(link.to) ? 'page' : undefined"
        >
          {{ link.label }}
        </NuxtLink>
      </nav>
      <p
        class="live"
        :class="{ 'live--off': !connected }"
      >
        <span
          class="live__dot"
          aria-hidden="true"
        />
        <!-- Only the state is announced, not every new sync time. -->
        <span class="live__label"><span role="status">{{ connected ? 'Live' : 'Offline · reconnecting' }}</span><span
          v-if="connected"
          class="live__time"
        > · synced {{ lastSync ? formatTime(lastSync) : '' }}</span></span>
      </p>
      <div
        v-if="user"
        class="account"
      >
        <p class="account__who">
          <span class="visually-hidden">Signed in as </span>
          <span class="account__name">{{ user.username }}</span>
          <span
            v-if="isAdmin"
            class="tag"
            title="Can change and delete every object and sees the imports of every user"
          >Admin</span>
        </p>
        <button
          class="link"
          :disabled="signingOut"
          @click="leave"
        >
          Sign out
        </button>
      </div>
    </header>

    <main class="main">
      <slot />
    </main>

    <TransitionGroup
      tag="ul"
      name="toast"
      class="toasts"
      aria-live="polite"
    >
      <li
        v-for="toast in toasts"
        :key="toast.id"
        class="toast"
        :class="`toast--${toast.kind}`"
      >
        <span class="toast__mark">
          <AppIcon :name="TOAST_ICONS[toast.kind]" />
        </span>
        <p class="toast__text">
          {{ toast.text }}
          <span
            v-if="toast.meta"
            class="toast__meta"
          >{{ toast.meta }}</span>
        </p>
        <button
          class="icon-button toast__close"
          aria-label="Dismiss"
          @click="dismiss(toast.id)"
        >
          <AppIcon name="close" />
        </button>
      </li>
    </TransitionGroup>
  </div>
</template>
