import { useApi } from "~/composables/useApi"
import type { LoginRequest, RegisterRequest, AuthUser } from "~/types/auth";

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
