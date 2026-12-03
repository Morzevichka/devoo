<script setup lang="ts">
import { type Server, type ServerRequest, type CredentialType, useServersApi } from '~/api/servers'

definePageMeta({ 
  layout: 'dashboard',
  middleware: 'auth',
  key: route => route.path
})
useHead({ title: 'Серверы проекта — Devoo' })

const api = useServersApi(String(useRoute().params.projectId))

const dialog = useTemplateRef('dialog')

const selected = shallowRef<Server>()

const error = ref<string>('');

const mode = ref<'create' | 'edit' | 'remove'>('create')
const titles = { 
  create: 'Создать сервер',
  edit: 'Изменить сервер',
  remove: 'Удалить сервер'
}

const name = ref('')
const host = ref('')
const user = ref('')
const port = ref('22')
const type = ref<CredentialType>('KEY')
const secret = ref('')
const needsSecret = computed(() =>
  mode.value === 'create'
    || type.value !== selected.value?.ssh_credential_type
)
const date = new Intl.DateTimeFormat('ru-RU', { dateStyle: 'short', timeStyle: 'short' })

const statuses: Record<string, { label: string; color: string }> = {
  ONLINE: { label: 'В сети', color: 'bg-success' },
  OFFILE: { label: 'Не в сети', color: 'bg-muted' },
  ERROR: { label: 'Ошибка', color: 'bg-destructive' },
  UNKNOWN: { label: "Неизвестно", color: "bg-muted" }
}

function open(action: typeof mode.value, server?: Server) {
  mode.value = action
  selected.value = server
  name.value = server?.name ?? ''
  host.value = server?.ssh_host ?? ''
  user.value = server?.ssh_user ?? ''
  port.value = String(server?.ssh_port ?? 22)
  type.value = server?.ssh_credential_type ?? 'KEY'
  secret.value = ''
  dialog.value?.open(action, name.value)
}

async function submit() {
  if (mode.value === 'remove') {
    await api.remove(selected.value!.id);
    return;
  }

  const body: ServerRequest = {
    name: name.value.trim(),
    ssh_host: host.value.trim(),
    ssh_user: user.value.trim(),
    ssh_port: Number(port.value),
    ssh_credential_type: type.value,
  };

  if (secret.value) {
    body.ssh_secret = secret.value;
  }

  if (mode.value === 'create') {
    await api.create(body)

    if (!secret.value) {
      throw Error("Поля секрета должно быть заполнено");
    }

  } else {
    await api.update(selected.value!.id, body)
  }
}
</script>

<template>
  <ResourcePage :api="api"
    title="Серверы проекта"
    empty-label="Пока нет серверов"
    icon="mdi:server-outline"
    :create-label="titles.create"
    :edit-label="titles.edit"
    :link="server => ({
      name: 'dashboard-projects-projectId-servers-serverId',
      params: {
        'projectId': server.project_id,
        'serverId': server.id
      }
    })"
    @create="open('create')"
    @edit="open('edit', $event)"
    @remove="open('remove', $event)"
  >
    <template #default="{ item }">
      <div class="flex items-center gap-2">
        <dt class="sr-only">Статус</dt>
        <dd class="flex items-center gap-2">
          <span aria-hidden="true" class="h-1.5 w-1.5 rounded-full" 
          :class="statuses[item.status]?.color ?? 'bg-muted'" />
          {{ statuses[item.status]?.label ?? (item.status || 'Неизвестен') }}
        </dd>
      </div>
      <div>
        <dt class="inline">Обновлён: </dt>
        <dd class="inline">
          {{ item.refresh_at && Number.isFinite(Date.parse(item.refresh_at)) ? date.format(Date.parse(item.refresh_at)) : '—' }}
        </dd>
      </div>
      <div>
        <dt class="inline">Компонентов: </dt>
        <dd class="inline">{{ item.components_count }}</dd>
      </div>
      <div>
        <dt class="inline">SSH-пользователь: </dt>
        <dd class="inline break-all">{{ item.ssh_user }}</dd>
      </div>
      <div>
        <dt class="inline">Порт: </dt>
        <dd class="inline">{{ item.ssh_port }}</dd>
      </div>
      <div>
        <dt class="inline">Доступ: </dt>
        <dd class="inline">{{ item.ssh_credential_type === 'KEY' ? 'SSH-ключ' : 'Пароль' }}</dd>
      </div>
    </template>

    <template #dialog="{ saved }">
      <ResourceDialog ref="dialog"
        :titles="titles"
        :submit="submit"
        @saved="saved"
        @closed="secret = ''"
      >
        <p
          v-if="error"
          role="alert"
          class="form-error"
        >
          {{ error }}
        </p>
        <UiField v-model="name"
          name="name"
          label="Название сервера" />
        <UiField v-model="host"
          name="ssh_host"
          label="SSH-хост" />
        <UiField v-model="user"
          name="ssh_user"
          label="SSH-пользователь" />
        <UiField v-model="port"
          name="ssh_port"
          label="SSH-порт"
          type="number"
          min="1"
          max="65535"
          step="1" />
        <fieldset>
          <legend class="mb-2 text-ui font-medium">Способ входа</legend>
          <div class="flex gap-4 text-ui" @change="secret = ''">
            <label><input v-model="type" type="radio" value="KEY" name="credential" /> SSH-ключ</label>
            <label><input v-model="type" type="radio" value="PASSWORD" name="credential" /> Пароль</label>
          </div>
        </fieldset>
        <label class="grid gap-2 text-ui font-medium">
          {{ type === 'KEY' ? 'Приватный SSH-ключ' : 'SSH-пароль' }}
          <textarea v-if="type === 'KEY'"
            v-model="secret"
            :required="needsSecret"
            rows="4" 
            spellcheck="false"
            class="rounded-control border border-border bg-surface p-3 font-mono" />
          <input v-else
            :required="needsSecret"
            v-model="secret"
            autocomplete="new-password"
            class="min-h-control rounded-control border border-border bg-surface px-4" />
          <span v-if="!needsSecret"
            class="text-meta text-muted">
            Оставьте поле пустым, чтобы сохранить текущий способ доступа.
          </span>
        </label>
      </ResourceDialog>
    </template>
  </ResourcePage>
</template>
