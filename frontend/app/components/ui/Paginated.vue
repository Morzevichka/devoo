<script setup lang="ts" generic="T">
import type { PageResponse } from '~/types/reponse';

const props = defineProps<{
  filterKey?: string;
  fetchPage: (page: number) => Promise<PageResponse<T>>
}>();

const items = shallowRef<T[]>([]);
const page = ref(0);
const totalPages = ref(0);
const loading = ref(true);
const loadError = ref(false);
let request = 0;

async function load(target = page.value) {
  const current = ++request;
  page.value = target;
  loading.value = true;
  loadError.value = false;
  try {
    const result = await props.fetchPage(target);

    if (current !== request) return;

    const last = Math.max(0, result.total_pages - 1);

    if (target > last) {
      await load(last);
      return;
    }

    items.value = result.items;
    totalPages.value = result.total_pages;
  } catch {
    if (current === request) loadError.value = true;
  } finally {
    if (current === request) loading.value = false;
  }
}

function refresh() {
  return load();
}

watch(() => props.filterKey, () => load(0));
onMounted(refresh);
</script>

<template>
  <slot
    :items="items"
    :loading="loading"
    :load-error="loadError"
    :refresh="refresh"
  />
  <nav class="mt-auto flex items-center justify-center gap-3 pt-6">
    <UiButton variant="secondary"
      size="compact"
      :disabled="loading || page === 0" 
      @click="load(page - 1)"
    >
      Назад
    </UiButton>
    <span aria-live="polite" class="text-ui text-muted">
      Страница {{ page + 1 }} из {{ Math.max(1, totalPages) }}
    </span>
    <UiButton variant="secondary" 
      size="compact" 
      :disabled="loading || page >= totalPages - 1"
      @click="load(page + 1)"
    >
      Далее
    </UiButton>
  </nav>
</template>
