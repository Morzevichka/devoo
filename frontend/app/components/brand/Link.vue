<script setup lang="ts">
withDefaults(defineProps<{
  size?: number
}>(), {
  size: 32
})
</script>

<template>
  <NuxtLink
    to="/"
    class="inline-flex items-center gap-2 text-xl font-semibold tracking-tight"
    aria-label="Devoo — главная"
  >
    <img src="/devoo.svg" alt="" :width="size" :height="size">
    Devoo
  </NuxtLink>
</template>
