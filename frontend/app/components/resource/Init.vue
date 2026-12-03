<script setup lang="ts">
defineProps<{
  loading: boolean; 
  emptyLabel: string; 
  createLabel: string; 
  icon: string;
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
      Загрузка…
    </p>

    <template v-else-if="loadError">
      <p role="alert">Не удалось загрузить данные.</p>
      <UiButton variant="secondary" @click="$emit('retry')">Повторить</UiButton>
    </template>

    <template v-else>
      <span class="mb-2 grid h-14 w-14 place-items-center rounded-card bg-accent-subtle text-accent">
        <Icon :name="icon" size="30" />
      </span>
      <h2 class="text-panel">{{ emptyLabel }}</h2>

      <UiButton @click="$emit('create')">
        {{ createLabel }}
      </UiButton>
    </template>
  </div>
</template>