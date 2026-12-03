<script setup lang="ts">

import { useProjectsApi } from '~/api/projects';

definePageMeta({ layout: 'dashboard', middleware: 'auth' });
useHead({ title: 'Проекты — Devoo' });

const api = useProjectsApi();

const view = ref<'grid' | 'list'>('grid');

const search = ref('');
const query = computed(() => search.value.trim().toLowerCase());
let allProjects: ReturnType<typeof api.getAll> | undefined;
let pageSize = 10;

async function fetchPage(page: number) {
  const term = query.value;
  if (!term) {
    const result = await api.getPageable(page);
    if (result.size > 0) pageSize = result.size;
    return result;
  }

  allProjects ??= api.getAll().catch(error => {
    allProjects = undefined;
    throw error;
  });
  const { items } = await allProjects;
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
  allProjects = undefined;
  refresh();
}

const dialog = useTemplateRef('projectDialog')
</script>

<template>
  <section class="projects-page flex flex-col p-5 md:p-8">
    <UiPaginated :filter-key="query"
      :fetch-page="fetchPage"
      v-slot="{ items, loading, loadError, refresh }"
    >
      <ProjectsHeader v-model="view" v-model:search="search"
        :show-actions="!loading && !loadError && items.length > 0"
        @create="dialog?.open('create')"
      />
      <div v-if="query && !loading && !loadError && !items.length" class="m-auto grid justify-items-center gap-3 py-12">
        <p role="status">Проекты с таким названием не найдены.</p>
        <UiButton variant="secondary" @click="search = ''">Сбросить поиск</UiButton>
      </div>
      <ProjectsInit v-else-if="loading || loadError || !items.length"
        :loading="loading"
        :load-error="loadError"
        @retry="refresh"
        @create="dialog?.open('create')"
      />
      <ProjectsCollection v-else
        :projects="items"
        :view="view"
        @rename="dialog?.open('rename', $event)"
        @remove="dialog?.open('remove', $event)"
      />
      <ProjectsDialog ref="projectDialog" @saved="afterSave(refresh)"/>
    </UiPaginated>
  </section>
</template>

<style scoped>
.projects-page { min-height: calc(100dvh - 74px); }
</style>
