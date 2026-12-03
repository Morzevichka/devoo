import { useAuthApi } from '~/api/auth'
import type { AuthUser, LoginRequest, RegisterRequest } from '~/api/auth'

type AuthSession =
  | { status: 'unchecked' | 'guest'; user: null }
  | { status: 'authenticated'; user: AuthUser }

export function useAuthSession() {
  return useState<AuthSession>('auth-session', () => 
    ({ status: 'unchecked', user: null })
  );
}

export function useAuth() {
  const session = useAuthSession()
  const api = useAuthApi();
  const authUser = computed(() => session.value.user);
  const status = computed(() => session.value.status);
  const isLoggedIn = computed(() => status.value === 'authenticated');

  function setUser(user: AuthUser | null) {
    session.value = user
      ? { status: 'authenticated', user }
      : { status: 'guest', user: null };
  }

  async function restore() {
    const previous = session.value;
    if (previous.status !== 'unchecked') return previous.user;

    let user: AuthUser | null;
    try {
      user = await api.me();
    } catch {
      if (session.value.status === 'guest') return null;

      user = null;
    }

    if (session.value === previous) setUser(user);
    return session.value.user;
  }

  async function login(body: LoginRequest) {
    const user = await api.login(body);
    setUser(user);
    return user;
  }

  async function register(body: RegisterRequest) {
    const user = await api.register(body);
    setUser(user);
    return user;
  }

  async function logout() {
    await api.logout();
    setUser(null);
    navigateTo("/login");
  }

  return { authUser, status, isLoggedIn, restore, login, register, logout }
}
