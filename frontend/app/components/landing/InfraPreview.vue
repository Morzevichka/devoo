<script setup lang="ts">
const nodes = [
  { host: 'api-prod-01', ip: '10.10.4.21', services: ['Nginx', 'API Gateway'] },
  { host: 'db-prod-01', ip: '10.10.4.22', services: ['PostgreSQL', 'PgBouncer'] },
]
const selected = ref(0)
const active = computed(() => nodes[selected.value]!)
</script>
<template>
  <section class="mx-auto max-w-5xl ui-window overflow-hidden text-left" aria-label="Демонстрация инфраструктуры">
    <header class="flex flex-wrap items-center justify-between gap-2 border-b border-border px-6 py-4 text-ui">
      <span class="font-semibold">Инфраструктура</span><span class="text-muted">Платформа API</span>
    </header>
    <div class="grid sm:grid-cols-[34%_1fr]">
      <aside class="rounded-bl-panel bg-surface p-5"><p class="mb-4 text-meta text-muted">Серверы проекта</p>
        <button v-for="(node, i) in nodes" :key="node.host" :aria-pressed="selected === i" @click="selected = i"
          class="mb-1 flex w-full items-center gap-3 rounded-control px-3 py-2 text-left font-mono text-ui" :class="selected === i && 'bg-background shadow-key'">
          <span class="h-2 w-2 rounded-full bg-accent"></span>{{ node.host }}
        </button>
      </aside>
      <div class="p-6 sm:p-8"><p class="font-mono text-meta text-muted">{{ active.ip }} / SSH</p>
        <h2 class="my-3 font-mono text-panel">{{ active.host }}</h2><p class="mb-4 text-ui text-muted">Программные компоненты</p>
        <div v-for="service in active.services" :key="service" class="flex justify-between border-t border-border py-3 text-ui">
          {{ service }} <span class="flex items-center gap-2 text-muted"><i aria-hidden="true" class="h-1.5 w-1.5 rounded-full bg-success"></i>Работает</span>
        </div>
      </div>
    </div>
  </section>
</template>
