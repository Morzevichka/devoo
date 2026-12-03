import { useApi } from "~/composables/useApi"

export type LoginRequest = {
  username: string
  password: string
}

export type RegisterRequest = {
  email: string
  login: string
  first_name: string
  last_name: string
  password: string
}

export type AuthUser = {
  id: string
  email: string
  login: string
  first_name: string
  last_name: string
  role: 'USER' | 'ADMIN'
}

export function useAuthApi() {
  const api = useApi();

  return {
    me: () => api.get<AuthUser>('/users/me'),

    login: (body: LoginRequest) => 
      api.post<AuthUser>('/auth/login', body),

    register: (body: RegisterRequest) =>
      api.post<AuthUser>('/auth/register', body),

    logout: () => api.post<void>('/auth/logout'),
  }
}
