import type { ListResponse, PageResponse } from '~/types/reponse'

export interface Project {
  id: string | number
  name: string
  server_count: number
  created_at: string
}

export function useProjectsApi() {
  const api = useApi()

  const basePath = '/projects';

  const path = (id: Project['id']) =>
    basePath + '/' + encodeURIComponent(String(id));

  return {
    getPageable: (page: number = 0) =>
      api.get<PageResponse<Project>>(`${basePath}?page=${page}`),

    getAll: () =>
      api.get<ListResponse<Project>>(`${basePath}/all`),

    create: (body: Pick<Project, 'name'>) =>
      api.post(basePath, body),

    update: (id: Project['id'], body: Pick<Project, 'name'>) =>
      api.put(path(id), body),

    remove: (id: Project['id']) => 
      api.delete(path(id)),
  }
}

