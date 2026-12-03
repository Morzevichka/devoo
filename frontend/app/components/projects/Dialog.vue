<script setup lang="ts">
import { useProjectsApi, type Project } from '~/api/projects'

const api = useProjectsApi()
const emit = defineEmits<{ saved: [] }>()

const dialog = ref<HTMLDialogElement>();
const mode = ref<'create' | 'rename' | 'remove'>('create');

const titles = {
  create: 'Создать проект',
  rename: 'Переименовать проект',
  remove: 'Удалить проект'
};

const selected = ref<Project>();

const name = ref('');
const busy = ref(false);
const error = ref('');

function open(action: typeof mode.value, project?: Project) {
  mode.value = action;
  selected.value = project;
  name.value = project?.name ?? '';
  error.value = '';
  nextTick(() => dialog.value?.showModal())
}

async function save() {
  if (busy.value) return;

  const title = name.value.trim();

  if (mode.value !== 'remove' && !title) {
    error.value = 'Введите название проекта.';
    return;
  }

  busy.value = true;
  error.value = '';

  try {
    if (mode.value === 'create') {
      await api.create({ name: title });
    } else if (mode.value === 'rename') {
      await api.update(selected.value!.id, { name: title });
    } else {
      await api.remove(selected.value!.id);
    }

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
    aria-labelledby="project-title" 
    class="ui-window m-auto w-full max-w-sm p-6 backdrop:bg-black/30" 
    @cancel="busy && $event.preventDefault()"
  >
    <form class="form-stack" @submit.prevent="save">
      <h2 id="project-title" class="text-panel">
        {{ titles[mode] }}
      </h2>
      <p v-if="mode === 'remove'" class="break-words text-muted">
        Удалить проект «{{ selected?.name }}»?
      </p>
      <UiField v-else v-model="name" name="name" label="Название проекта" autocomplete="off" autofocus />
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
          {{ busy ? 'Подождите…' : mode === 'rename' ? 'Сохранить' : titles[mode] }}
        </UiButton>
      </div>
    </form>
  </dialog>
</template>
