<script setup lang="ts" generic="T extends { id: string; name: string }">

import type { PageResponse, ListResponse } from '~/types/reponse'
import type { RouteLocationRaw } from 'vue-router'

const props = defineProps<{
  title: string;
  icon: string;
  emptyLabel: string;
  createLabel: string;
  editLabel: string;
  api: {
    getAll: () => Promise<ListResponse<T>>;
    getPageable: (page: number) => Promise<PageResponse<T>>;
  };
  link?: (item: T) => RouteLocationRaw
}>();

const emit = defineEmits<{
  create: [];
  edit: [item: T];
  remove: [item: T];
}>();

const view = ref<'grid' | 'list'>('grid');

const search = ref('');
const query = computed(() => search.value.trim().toLowerCase());

let allItems: Promise<ListResponse<T>> | undefined;
let pageSize = 20;

async function fetchPage(page: number) {
  const term = query.value;
  if (!term) {
    const result = await props.api.getPageable(page);

    if (result.size > 0) pageSize = result.size;

    return result;
  }

  allItems ??= props.api.getAll().catch(error => {
    allItems = undefined;
    throw error;
  });

  const { items } = await allItems;

  const matches = items.filter(project => project.name.toLowerCase().includes(term));

  return {
    items: matches.slice(page * pageSize, (page + 1) * pageSize),
    total: matches.length,
    page,
    size: pageSize,
    total_pages: Math.ceil(matches.length / pageSize),
  };
}

function afterSave(refresh: () => void) {
  allItems = undefined;
  refresh();
}
</script>

<template>
  <section class="resource-page flex flex-col p-5 md:p-8">
    <UiPaginated :filter-key="query"
      :fetch-page="fetchPage"
      v-slot="{ items, loading, loadError, refresh }"
    >
      <ResourceHeader :title="title"
        :create-label="createLabel" 
        v-model="view" 
        v-model:search="search"
        :show-actions="!loading && !loadError && items.length > 0"
        @create="emit('create')"
      />

      <div v-if="query && !loading && !loadError && !items.length" 
        class="m-auto grid justify-items-center gap-3 py-12"
      >
        <p role="status">По этому названию ничего не найдено.</p>
        <UiButton variant="secondary" @click="search = ''">Сбросить поиск</UiButton>
      </div>

      <ResourceInit v-else-if="loading || loadError || !items.length"
        :empty-label="emptyLabel" 
        :create-label="createLabel" 
        :icon="icon" 
        :loading="loading"
        :load-error="loadError"
        @retry="refresh"
        @create="emit('create')"
      />

      <ResourceCollection v-else 
        :icon="icon" 
        :edit-label="editLabel" 
        :link="link"
        :items="items"
        :view="view"
        @edit="emit('edit', $event)"
        @remove="emit('remove', $event)"
        v-slot="{ item }"
      >
        <slot :item="item" />
      </ResourceCollection>

      <slot name="dialog" :saved="() => afterSave(refresh)" />
    </UiPaginated>
  </section>
</template>

<style scoped>
.resource-page { min-height: calc(100dvh - 74px); }
</style>
