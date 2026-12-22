<script setup lang="ts">
// The few icons of the interface, drawn with one 1.5px stroke on a 16px grid.
defineProps<{
  name: 'close' | 'sort' | 'sort-asc' | 'sort-desc' | 'alert' | 'error' | 'arrow' | 'chevron-left' | 'chevron-right' | 'chevron-down' | 'plus' | 'pencil' | 'trash' | 'download'
}>()
</script>

<template>
  <svg
    class="icon"
    viewBox="0 0 16 16"
    width="16"
    height="16"
    fill="none"
    stroke="currentColor"
    stroke-width="1.5"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <path
      v-if="name === 'close'"
      d="m4 4 8 8M12 4l-8 8"
    />
    <path
      v-else-if="name === 'sort'"
      d="m5 6 3-3 3 3M5 10l3 3 3-3"
      opacity="0.55"
    />
    <path
      v-else-if="name === 'sort-asc'"
      d="m4.5 9.5 3.5-4 3.5 4"
    />
    <path
      v-else-if="name === 'sort-desc'"
      d="m4.5 6.5 3.5 4 3.5-4"
    />
    <template v-else-if="name === 'alert'">
      <circle
        cx="8"
        cy="8"
        r="6"
      />
      <path d="M8 4.75v3.75M8 11h.01" />
    </template>
    <template v-else-if="name === 'error'">
      <path d="M8 2.5 14 13H2Z" />
      <path d="M8 6.5v3M8 11.25h.01" />
    </template>
    <path
      v-else-if="name === 'arrow'"
      d="M3 8h10M9 4l4 4-4 4"
    />
    <path
      v-else-if="name === 'chevron-left'"
      d="m10 3.5-4.5 4.5 4.5 4.5"
    />
    <path
      v-else-if="name === 'chevron-right'"
      d="m6 3.5 4.5 4.5L6 12.5"
    />
    <path
      v-else-if="name === 'chevron-down'"
      d="m3.5 6 4.5 4.5L12.5 6"
    />
    <path
      v-else-if="name === 'plus'"
      d="M8 3.25v9.5M3.25 8h9.5"
    />
    <path
      v-else-if="name === 'pencil'"
      d="M10.25 3 13 5.75 5.75 13H3v-2.75ZM8.75 4.5l2.75 2.75"
    />
    <path
      v-else-if="name === 'trash'"
      d="M2.75 4.5h10.5M6.25 4.5V2.75h3.5V4.5M4.25 4.5l.6 8.75h6.3l.6-8.75"
    />
    <path
      v-else-if="name === 'download'"
      d="M8 2.5v7.5M4.75 6.75 8 10l3.25-3.25M3 13.25h10"
    />
  </svg>
</template>
