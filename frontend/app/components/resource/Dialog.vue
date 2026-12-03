<script setup lang="ts">
const props = defineProps<{
  titles: Record<'create' | 'edit' | 'remove', string>
  submit: () => Promise<void>
}>()
const emit = defineEmits<{ saved: []; closed: [] }>()

const dialog = ref<HTMLDialogElement>();
const mode = ref<'create' | 'edit' | 'remove'>('create');

const selectedName = ref('');
const busy = ref(false);
const error = ref('');

function open(action: typeof mode.value, name = '') {
  mode.value = action;
  selectedName.value = name;
  error.value = '';
  nextTick(() => dialog.value?.showModal())
}

async function save() {
  if (busy.value) return;

  busy.value = true;
  error.value = '';

  try {
    await props.submit();
    dialog.value?.close();
    emit('saved');
  } catch {
    error.value = 'Не удалось сохранить изменение. Попробуйте ещё раз.';
  } finally { 
    busy.value = false;
  }
}

defineExpose({ open })
</script>

<template>
  <dialog ref="dialog" 
    aria-labelledby="resource-title" 
    class="ui-window m-auto w-full max-w-md max-h-[90dvh] overflow-y-auto p-6 backdrop:bg-black/30" 
    @close="$emit('closed')" 
    @cancel="busy && $event.preventDefault()"
  >
    <form class="form-stack" @submit.prevent="save">
      <h2 id="resource-title" class="text-panel">
        {{ titles[mode] }}
      </h2>
      <p v-if="mode === 'remove'" class="break-words text-muted">
        Удалить «{{ selectedName }}»?
      </p>
      <slot v-else />
      <p v-if="error" role="alert" class="form-error">
        {{ error }}
      </p>
      <div class="flex justify-end gap-2">
        <UiButton type="button" 
          variant="secondary" 
          :disabled="busy" 
          @click="dialog?.close()">
          Отмена
        </UiButton>
        <UiButton type="submit" :disabled="busy">
          {{ busy ? 'Подождите…' : mode === 'edit' ? 'Сохранить' : titles[mode] }}
        </UiButton>
      </div>
    </form>
  </dialog>
</template>