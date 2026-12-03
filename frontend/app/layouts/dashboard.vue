<script setup lang="ts">
const route = useRoute()
const { authUser, logout } = useAuth()

const groups = [
  [
    { id: 'projects', icon: 'mdi:folder-outline', label: 'Проекты' },
  ],
  [
    { id: 'account', icon: 'mdi:account-outline', label: 'Профиль' },
    { id: 'security', icon: 'mdi:lock-outline', label: 'Безопасность' },
    { id: 'alerts', icon: 'mdi:bell-outline', label: 'Уведомления' }
  ],
] as const

const pinned = ref(false)
const hovered = ref(false)
const expanded = computed(() => pinned.value || hovered.value)

function enterMenu(event: PointerEvent) {
  hovered.value = event.pointerType === 'mouse'
}

type MenuItem = (typeof groups)[number][number]

function destination(item: MenuItem) {
  return `/dashboard/${item.id}`;
}

const section = computed(() => {
  const name = groups.flat()
    .find(item => item.id === route.name?.toString().split("-").at(1))?.label;
  return name;
});

const router = useRouter();

const labels: Record<string, string> = {
  ...Object.fromEntries(groups.flat().map(item => [item.id, item.label])),
  dashboard: 'Рабочее пространство',
  servers: 'Серверы',
  serverId: 'Сервер',
}

const breadcrumbs = computed(() => {
  const items = [{ to: '/', label: 'Главная' }]
  const current = route.matched.at(-1)
  if (!current) return items

  const records = new Map(router.getRoutes().map(record => [record.path, record]))
  let pattern = ''
  for (const segment of current.path.split('/').filter(Boolean)) {
    pattern += '/' + segment
    const record = records.get(pattern)
    if (!record?.name) continue

    // Передаём родительской странице только параметры её маршрута.
    const params = Object.fromEntries(
      [...pattern.matchAll(/:(\w+)/g)].map(([, key]) => [key!, route.params[key!]!])
    )
    const to = router.resolve({ name: record.name, params }).path
    const key = segment.replace(/^:/, '').split(/[(@?*+]/)[0] || segment
    const label = typeof record.meta.breadcrumb === 'string'
      ? record.meta.breadcrumb
      : labels[key] ?? key.replace(/[-_]/g, ' ')
    items.push({ to, label })
  }
  return items
})

const error = ref('')
const initials = computed(() => 
  [authUser.value?.first_name, authUser.value?.last_name]
    .map(name => name?.trim().charAt(0))
    .join('')
    .toUpperCase() || authUser.value?.login.charAt(0).toUpperCase()
)
</script>

<template>
  <div class="workspace" :class="{ expanded }">
    <aside id="workspace-menu" @pointerenter="enterMenu" @pointerleave="hovered = false" class="flex min-h-0 flex-col overflow-y-auto p-2 text-ui">
      <NuxtLink to="/" aria-label="Devoo — главная" class="menu-item mb-6 font-semibold">
        <img src="/devoo.svg" width="26" height="26" alt="" />
        <span class="menu-label">Devoo</span>
      </NuxtLink>

      <nav>
        <div v-for="(group, index) in groups" :key="index" class="menu-group">
          <NuxtLink 
            v-for="item in group" 
            :to="destination(item)" 
            :key="item.id" 
            class="menu-item"
            :data-selected="section === item.label || undefined"
            :aria-label="item.label" 
            :title="item.label">
            <Icon aria-hidden="true" :name="item.icon" />
            <span class="menu-label">{{ item.label }}</span>
          </NuxtLink>
        </div>
      </nav>

      <button class="menu-item mt-auto" aria-label="Выйти" title="Выйти" @click="logout">
        <Icon aria-hidden="true" name="mdi:logout" />
        <span class="menu-label">Выйти</span>
      </button>
    </aside>

    <main class="ui-window relative z-10 m-2 ml-0 min-w-0 overflow-auto">
      <header class="flex h-14 items-center gap-3 border-b border-border px-3 sm:px-5">
        <button class="grid h-8 w-8 shrink-0 place-items-center rounded-control bg-secondary text-muted shadow-key"
          :aria-expanded="expanded" 
          :aria-label="pinned ? 'Открепить меню' : 'Закрепить меню'"
          aria-controls="workspace-menu" 
          @click="pinned = !pinned">
          <Icon aria-hidden="true" name="mdi:page-layout-sidebar-left" />
        </button>
        <nav aria-label="Хлебные крошки" class="min-w-0 overflow-x-auto">
          <ol class="flex items-center gap-2 whitespace-nowrap text-ui">
            <li v-for="(crumb, index) in breadcrumbs" :key="crumb.to" class="flex items-center gap-2">
              <span v-if="index" aria-hidden="true" class="text-muted">/</span>
              <NuxtLink v-if="index < breadcrumbs.length - 1" :to="crumb.to" class="text-muted hover:underline">{{ crumb.label }}</NuxtLink>
              <h1 v-else aria-current="page" class="text-ui">{{ crumb.label }}</h1>
            </li>
          </ol>
        </nav>
        <NuxtLink to="/dashboard/account" class="ml-auto grid h-8 w-8 shrink-0 place-items-center rounded-full bg-accent-subtle text-meta" :title="authUser?.login">
          {{ initials }}
        </NuxtLink>
      </header>

      <p v-if="error" role="alert" class="form-error m-4">{{ error }}</p>

      <slot />

    </main>
  </div>
</template>

<style scoped>
.workspace {
  @apply grid h-dvh bg-surface;
  transition: grid-template-columns 200ms cubic-bezier(.77, 0, .175, 1);
  grid-template-columns: 64px minmax(0, 1fr);
}

.workspace.expanded {
  grid-template-columns: min(200px, 52vw) minmax(0, 1fr);
}

.menu-item {
  @apply relative flex min-h-11 w-full items-center justify-start gap-3 overflow-hidden whitespace-nowrap rounded-control pl-[15px] text-muted hover:bg-background; 
}

.menu-item > :first-child { flex-shrink: 0; }

.menu-item img { margin-left: -4px; }

.menu-label { opacity: 0; transition: opacity 140ms ease-out; }

.expanded .menu-label { opacity: 1; }

@media (prefers-reduced-motion: reduce) {
  .workspace, .menu-label { transition: none; }
}

.menu-group + .menu-group {
  @apply mt-3 border-t border-border pt-3;
}

.menu-item[data-selected] {
  @apply bg-secondary font-medium text-foreground shadow-key;
}

.menu-item[data-selected]::before {
  content: ''; @apply absolute left-0 h-4 w-0.5 rounded-full bg-accent;
}

</style>
