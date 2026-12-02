import { useAuthApi } from '~/api/auth'
import type { AuthUser, LoginRequest, RegisterRequest } from '~/types/auth'

type AuthSession =
  | { status: 'unchecked' | 'guest'; user: null }
  | { status: 'authenticated'; user: AuthUser }

export function useAuth() {
  const session = useState<AuthSession>('auth-session', () => ({ status: 'unchecked', user: null }))
  const api = useAuthApi()
  const authUser = computed(() => session.value.user)
  const status = computed(() => session.value.status)
  const isLoggedIn = computed(() => status.value === 'authenticated')

  function setUser(user: AuthUser | null) {
    session.value = user
      ? { status: 'authenticated', user }
      : { status: 'guest', user: null }
  }

  async function restore() {
    const previous = session.value
    if (previous.status !== 'unchecked') return previous.user

    let user: AuthUser | null
    try {
      user = await api.me()
    } catch (error) {
      if ((error as { response?: Response }).response?.status !== 401) throw error
      user = null
    }

    if (session.value === previous) setUser(user)
    return session.value.user
  }

  async function login(body: LoginRequest) {
    const user = await api.login(body)
    setUser(user)
    return user
  }

  async function register(body: RegisterRequest) {
    const user = await api.register(body)
    setUser(user)
    return user
  }

  async function logout() {
    await api.logout()
    setUser(null)
  }

  return { authUser, status, isLoggedIn, restore, login, register, logout }
}
