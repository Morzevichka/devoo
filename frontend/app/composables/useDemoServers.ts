import type { Server, ServerInput } from '~/api/servers'

const pageSize = 4

function seedServers(projectId: string): Server[] {
  return ['api-prod-01', 'db-prod-01', 'worker-01', 'cache-01', 'api-stage-01', 'monitor-01'].map((name, index) => ({
    id: crypto.randomUUID(),
    name,
    project_id: projectId,
    refresh_at: new Date(Date.now() - index * 60_000).toISOString(),
    components_count: index + 1,
    status: index === 2 ? 'error' : index === 3 ? 'offline' : 'online',
    ssh_user: index === 1 ? 'postgres' : 'deploy',
    ssh_port: index === 4 ? 2222 : 22,
    ssh_credential_type: index === 4 ? 'password' : 'key',
  }))
}

function publicFields({ name, ssh_user, ssh_port, ssh_credential_type }: ServerInput) {
  return { name, ssh_user, ssh_port, ssh_credential_type }
}

export function useDemoServers(projectId: string) {
  const servers = useState<Server[]>('demo-servers:' + projectId, () => seedServers(projectId))

  function indexOf(id: Server['id']) {
    const index = servers.value.findIndex(server => server.id === id)
    if (index < 0) throw new Error('Сервер не найден')
    return index
  }

  return {
    async getPageable(page = 0) {
      const total = servers.value.length
      return {
        items: servers.value.slice(page * pageSize, (page + 1) * pageSize),
        page, size: pageSize, total, total_pages: Math.ceil(total / pageSize),
      }
    },
    async getAll() {
      return { items: [...servers.value] }
    },
    async create(body: ServerInput) {
      servers.value.unshift({
        id: crypto.randomUUID(), project_id: projectId, ...publicFields(body),
        refresh_at: null, components_count: 0, status: 'offline',
      })
    },
    async update(id: Server['id'], body: ServerInput) {
      Object.assign(servers.value[indexOf(id)]!, publicFields(body))
    },
    async remove(id: Server['id']) {
      servers.value.splice(indexOf(id), 1)
    },
  }
}
