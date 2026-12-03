<script setup lang="ts">
defineProps<{ 
  showActions: boolean; 
  title: string; 
  createLabel: string;
}>();

defineEmits<{ create: [] }>()

const view = defineModel<'grid' | 'list'>({ required: true });

const search = defineModel<string>('search', { required: true });

const views = [
  { id: 'grid', label: 'Плитки', icon: 'mdi:view-grid-outline' },
  { id: 'list', label: 'Список', icon: 'mdi:format-list-bulleted' },
] as const;
</script>

<template>
  <header class="mb-6 flex flex-wrap items-center justify-between gap-4">
    <h1>{{ title }}</h1>
    <div class="flex flex-wrap items-center gap-3">
      <label class="flex items-center gap-2 rounded-control border border-border px-3 focus-within:border-accent">
        <Icon name="mdi:magnify" aria-hidden="true" class="text-muted" />
        <input v-model="search" 
          type="search" 
          aria-label="Поиск по названию"
          placeholder="Поиск по названию" 
          class="min-h-compact w-40 bg-transparent text-ui outline-none" />
      </label>
      <div v-if="showActions" aria-label="Вид коллекции"
        class="flex rounded-control bg-surface p-1"
      >
        <UiButton v-for="item in views"
          :key="item.id"
          variant="ghost"
          size="compact"
          :aria-label="item.label"
          :title="item.label"
          :aria-pressed="view === item.id" 
          :class="view === item.id 
            ? 'bg-background shadow-key' 
            : 'text-muted'" 
          @click="view = item.id"
        >
          <Icon :name="item.icon" />
        </UiButton>
      </div>
      <UiButton v-if="showActions" size="compact" @click="$emit('create')">
        {{ createLabel }}
      </UiButton>
    </div>
  </header>
</template>