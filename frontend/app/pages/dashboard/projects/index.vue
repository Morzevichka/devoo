<script setup lang="ts">
import { useProjectsApi, type Project } from '~/api/projects'

definePageMeta({ layout: 'dashboard', middleware: 'auth' })
useHead({ title: 'Проекты — Devoo' })

const api = useProjectsApi();

const dialog = useTemplateRef('dialog');

const selected = shallowRef<Project>();

const mode = ref<'create' | 'edit' | 'remove'>('create');

const titles = { 
  create: 'Создать проект', 
  edit: 'Переименовать проект', 
  remove: 'Удалить проект'
};

const name = ref('')
const date = new Intl.DateTimeFormat('ru-RU', { dateStyle: 'medium' })

function open(action: typeof mode.value, project?: Project) {
  mode.value = action
  selected.value = project
  name.value = project?.name ?? ''
  dialog.value?.open(action, name.value)
}

async function submit() {
  const body = { name: name.value.trim() }

  if (mode.value === 'create') {
    await api.create(body)
  } else if (mode.value === 'edit') {
    await api.update(selected.value!.id, body) 
  } else {
    await api.remove(selected.value!.id)
  }
}
</script>

<template>
  <ResourcePage :api="api" 
    title="Проекты" 
    empty-label="Пока нет проектов" 
    icon="mdi:folder-outline"
    :create-label="titles.create" 
    :edit-label="titles.edit"
    :link="project => ({ name: 'dashboard-projects-projectId-servers', params: { projectId: project.id } })"
    @create="open('create')" 
    @edit="open('edit', $event)" 
    @remove="open('remove', $event)"
  >
    <template #default="{ item }">
      <div>
        <dt class="inline">Серверов: </dt>
        <dd class="inline">{{ item.server_count }}</dd>
      </div>
      <div>
        <dt class="inline">Создан: </dt>
        <dd class="inline">{{ Number.isFinite(Date.parse(item.created_at)) ? date.format(Date.parse(item.created_at)) : '—' }}</dd>
      </div>
    </template>
    <template #dialog="{ saved }">
      <ResourceDialog ref="dialog" 
        :titles="titles"
        :submit="submit"
        @saved="saved"
      >
        <UiField v-model="name"
          name="name"
          label="Название проекта"
          pattern=".*\S.*"
          autofocus
        />
      </ResourceDialog>
    </template>
  </ResourcePage>
</template>
