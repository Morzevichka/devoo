<script setup lang="ts">
const Link = resolveComponent('NuxtLink')
const props = withDefaults(defineProps<{
  to?: string
  variant?: 'primary' | 'secondary' | 'ghost'
  size?: 'compact' | 'default'
  disabled?: boolean
  secondary?: boolean
}>(), { size: 'default' })

const styles = {
  primary: 'bg-primary text-primary-foreground hover:opacity-90',
  secondary: 'bg-secondary text-secondary-foreground shadow-key hover:bg-surface',
  ghost: 'text-muted hover:bg-surface hover:text-foreground',
}
</script>

<template>
  <component
    :is="to && !disabled ? Link : 'button'"
    :to="to && !disabled ? to : undefined"
    :disabled="disabled"
    class="inline-flex items-center justify-center rounded-control text-ui font-medium disabled:cursor-not-allowed disabled:opacity-50"
    :class="[styles[props.variant ?? (secondary ? 'secondary' : 'primary')],
      size === 'compact' ? 'min-h-compact px-3' : 'min-h-control px-5']">
    <slot />
  </component>
</template>
