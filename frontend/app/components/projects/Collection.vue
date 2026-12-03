<script setup lang="ts">
import type { Project } from '~/api/projects'

defineProps<{
  projects: Project[];
  view: 'grid' | 'list'
}>();

defineEmits<{ 
  rename: [project: Project];
  remove: [project: Project]
}>()

const dateFormat =
  new Intl.DateTimeFormat('ru-RU', {
    day: 'numeric',
    month: 'short',
    year: 'numeric'
  });

function formatDate(value: string) {
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '—' : dateFormat.format(date)
}
</script>
<template>
  <ul :class="view === 'grid' ? 'project-grid grid gap-6' : 'divide-y divide-border border-y border-border'">
    <li v-for="project in projects"
      :key="project.id"
      class="relative min-w-0"
      :class="view === 'grid' ? 'flex aspect-square ui-window flex-col p-5' : 'flex flex-wrap items-center gap-x-6 gap-y-2 py-4'"
    >
      <div class="flex min-w-0 items-center gap-3"
        :class="view === 'list' && 'flex-1'"
      >
        <Icon name="mdi:folder-outline"
          size="22"
          class="shrink-0 text-accent"
        />
        <h2 class="text-body font-medium [overflow-wrap:anywhere]">
          <NuxtLink :to="{
              name: 'dashboard-projects-id-servers',
              params: { id: project.id }
            }"
            class="after:absolute after:inset-0 after:rounded-[inherit] ">
            {{ project.name }}
          </NuxtLink>
        </h2>
      </div>
      <dl class="flex flex-wrap gap-x-5 gap-y-1 text-ui text-muted" :class="view === 'grid' ? 'mt-auto flex-col pb-4 pt-5' : 'max-md:order-last max-md:w-full'">
        <div class="flex gap-1">Серверов: {{ project.server_count }}</div>
        <div class="flex gap-1">Создан: <time :datetime="project.created_at">{{ formatDate(project.created_at) }}</time></div>
      </dl>
      <div class="flex gap-1" :class="view === 'grid' && 'justify-end border-t border-border pt-2'">
        <UiButton variant="ghost"
          size="compact"
          class="action relative z-10"
          title="Переименовать"
          @click="$emit('rename', project)"
        >
          <Icon name="mdi:pencil-outline" />
        </UiButton>
        <UiButton variant="ghost"
          size="compact"
          class="action relative z-10"
          title="Удалить"
          @click="$emit('remove', project)"
        >
          <Icon name="mdi:trash-can-outline" />
        </UiButton>
      </div>
    </li>
  </ul>
</template>

<style scoped>
.project-grid {
  --tile-min: 320px;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, var(--tile-min)), 1fr));
}
@media (min-width: 1280px) {
  .project-grid { --tile-min: 320px; }
}
.action {
  @apply grid h-8 w-8 place-items-center rounded-control text-muted hover:bg-surface hover:text-foreground;
}
</style>
