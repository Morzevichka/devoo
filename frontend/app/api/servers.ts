import type { ListResponse, PageResponse } from '~/types/reponse'

export type CredentialType = 'KEY' | 'PASSWORD'

export interface Server {
  id: string;
  name: string;
  project_id: string;
  refresh_at: string | null;
  components_count: number;
  status: string;
  ssh_host: string;
  ssh_user: string;
  ssh_port: number;
  ssh_credential_type: CredentialType;
}

export type ServerRequest =
Pick<Server, 'name' | 'ssh_host' | 'ssh_user' | 'ssh_port' | 'ssh_credential_type'>
& {
    ssh_secret?: string;
};

export function useServersApi(projectId: string) {
  const api = useApi();

  const base = '/projects/' + encodeURIComponent(projectId) + '/servers';
  const path = (id: Server['id']) => base + '/' + encodeURIComponent(id);

  return {
    getPageable: (page = 0) =>
      api.get<PageResponse<Server>>(base + '?page=' + page),

    getAll: () => api.get<ListResponse<Server>>(base + '/all'),

    create: (body: ServerRequest) => api.post(base, body),

    update: (id: Server['id'], body: ServerRequest) => api.put(path(id), body),

    remove: (id: Server['id']) => api.delete(path(id)),
  }
}
