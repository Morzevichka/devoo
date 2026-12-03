<script setup lang="ts">
defineProps<{
  loading: boolean;
  loadError: boolean;
}>();
defineEmits<{
  retry: [];
  create: []
}>();
</script>

<template>
  <div class="m-auto grid max-w-sm justify-items-center gap-3 py-12 text-center">
    <p v-if="loading" role="status" class="text-muted">
      Загружаем проекты…
    </p>

    <template v-else-if="loadError">
      <p role="alert">Не удалось загрузить проекты.</p>
      <UiButton variant="secondary" @click="$emit('retry')">Повторить</UiButton>
    </template>

    <template v-else>
      <span class="mb-2 grid h-14 w-14 place-items-center rounded-card bg-accent-subtle text-accent"><Icon name="mdi:folder-outline" size="30" /></span>
      <h2 class="text-panel">Пока нет проектов</h2>
      <p class="mb-2 text-muted">
        Создайте свой первый проект
      </p>
      <UiButton @click="$emit('create')">
        Создать проект
      </UiButton>
    </template>
  </div>
</template>
