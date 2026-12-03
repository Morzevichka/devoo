<script setup lang="ts" generic="T extends { id: string | number; name: string }">
import type { RouteLocationRaw } from 'vue-router'

defineProps<{
  items: T[];
  view: 'grid' | 'list';
  icon: string; 
  editLabel: string;
  link?: (item: T) => RouteLocationRaw;
}>();
defineEmits<{
  edit: [item: T];
  remove: [item: T];
  }>();

</script>
<template>
  <ul :class="view === 'grid'
    ? 'resource-grid grid gap-6'
    : 'divide-y divide-border border-y border-border'"
  >
    <li v-for="item in items"
      :key="item.id"
      class="relative min-w-0"
      :class="view === 'grid' 
        ? 'flex aspect-square ui-window flex-col p-5' 
        : 'flex flex-wrap items-center gap-x-6 gap-y-2 py-4'"
    >
      <div class="flex min-w-0 items-center gap-3"
        :class="view === 'list' && 'flex-1'"
      >
        <Icon :name="icon"
          size="22"
          class="shrink-0 text-accent"
        />
        <h2 class="text-body font-medium [overflow-wrap:anywhere]">
          <NuxtLink v-if="link"
            :to="link(item)"
            class="after:absolute after:inset-0 after:rounded-[inherit]"
          >
            {{ item.name }}
          </NuxtLink>
          <template v-else>
            {{ item.name }}
          </template>
        </h2>
      </div>
      <dl class="flex flex-wrap gap-x-5 gap-y-1 text-ui text-muted" 
        :class="view === 'grid'
          ? 'mt-auto flex-col pb-4 pt-5'
          : 'max-md:order-last max-md:w-full'"
      >
        <slot :item="item" />
      </dl>
      <div class="flex gap-1" :class="view === 'grid' && 'justify-end border-t border-border pt-2'">
        <UiButton variant="ghost"
          size="compact"
          class="action relative z-10"
          :title="editLabel"
          @click="$emit('edit', item)"
        >
          <Icon name="mdi:pencil-outline" />
        </UiButton>
        <UiButton variant="ghost"
          size="compact"
          class="action relative z-10"
          title="Удалить"
          @click="$emit('remove', item)"
        >
          <Icon name="mdi:trash-can-outline" />
        </UiButton>
      </div>
    </li>
  </ul>
</template>

<style scoped>
.resource-grid {
  --tile-min: 220px;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, var(--tile-min)), 1fr));
}
@media (min-width: 1280px) {
  .resource-grid { --tile-min: 280px; }
}
.action {
  @apply grid h-8 w-8 place-items-center rounded-control text-muted hover:bg-surface hover:text-foreground;
}
</style>
