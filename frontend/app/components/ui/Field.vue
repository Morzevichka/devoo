<script setup lang="ts">
defineOptions({ inheritAttrs: false });

defineProps<{
  label: string;
  name: string;
  type?: string;
  hint?: string;
  error?: string;
}>();

const id = useId();
const value = defineModel<string>({ required: true });
</script>

<template>
  <label class="grid gap-2 text-ui font-medium">
    {{ label }}
    <input 
      v-model="value" 
      v-bind="$attrs" 
      :aria-invalid="error ? true : undefined" 
      :aria-describedby="error || hint ? id : undefined" 
      :name="name" 
      :type="type || 'text'" required
      class="min-h-control w-full rounded-control border border-border bg-surface px-4 py-2 text-base font-normal focus:border-transparent focus:bg-background focus:outline focus:outline-2 focus:outline-ring focus:outline-offset-[-2px]">
    <span 
      v-if="error || hint" 
      :id="id" 
      class="text-meta font-normal" 
      :class="error ? 'form-error' : 'text-muted'">
      {{ error || hint }}
    </span>
  </label>
</template>