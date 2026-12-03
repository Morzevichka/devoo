import type { HTTPMethod } from 'h3';
import type { FetchOptions } from 'ofetch';

const CSRF_COOKIE = 'XSRF-TOKEN';
const CSRF_ENDPOINT = '/auth/csrf';
const REFRESH_ENDPOINT = '/auth/refresh';

const SESSION_COOKIES = new Set([
  'access_token',
  'refresh_token',
  CSRF_COOKIE
]);

const SAFE_METHODS = new Set([
  'GET',
  'HEAD',
  'OPTIONS',
  'TRACE'
]);

type HttpOptions = Pick<FetchOptions<'json'>, 'query' | 'headers' | 'signal' | 'timeout'> & {
  method?: HTTPMethod | Lowercase<HTTPMethod>;
  body?: string | object;
  refreshOn401?: boolean;
}

type MethodOptions = Omit<HttpOptions, 'method'>;
type BodyOptions = Omit<MethodOptions, 'body'>;

function normalizeMethod(method: HttpOptions['method'] = 'GET'): HTTPMethod {
  return method.toUpperCase() as HTTPMethod;
}

function parseCookies(header: string) {
  const cookies = new Map<string, string>();

  for (const pair of header.split(';')) {
    const equals = pair.indexOf('=');

    if (equals < 1) continue;

    const name = pair.slice(0, equals).trim();

    if (SESSION_COOKIES.has(name) && !cookies.has(name)) {
      cookies.set(name, pair.slice(equals + 1).trim())
    }
  }
  return cookies;
};

function updateCookies(cookies: Map<string, string>, header: string) {
  const [pair = '', ...attributes] = header.split(';');
  const equals = pair.indexOf('=');

  if (equals < 1) return;

  const name = pair.slice(0, equals).trim()

  if (!SESSION_COOKIES.has(name)) return;

  const maxAge = attributes
    .map(value => value.trim())
    .find(value => /^max-age=/i.test(value));

  const expires = attributes
    .map(value => value.trim())
    .find(value => /^expires=/i.test(value));

  const expired = maxAge !== undefined && /^-?\d+$/.test(maxAge.slice(8))
    ? Number(maxAge.slice(8)) <= 0
    : expires !== undefined &&
      Date.parse(expires.slice(8)) <= Date.now();

  if (expired) cookies.delete(name);
  else cookies.set(name, pair.slice(equals + 1).trim());
}

export default defineNuxtPlugin(async () => {
  const config = useRuntimeConfig()

  const baseURL = new URL(
    import.meta.server
      ? config.apiInternalBase
      : config.public.apiBase
  );

  const basePath = baseURL.pathname.replace(/\/+$/, '') + '/';

  const event = import.meta.server 
    ? useRequestEvent()
    : undefined;

  const requestCookies = import.meta.server 
    ? useRequestHeaders(['cookie']).cookie 
    : undefined;

  const cookies = parseCookies(requestCookies ?? '');

  const h3 = import.meta.server 
    ? await import('h3')
    : undefined;

  let session: { refresh?: Promise<void> } = {};
  let csrfRequest: Promise<void> | undefined;

  const client = $fetch.create({
    credentials: 'include',
    redirect: 'error',
    retry: false,
    onRequest({ options }) {
      options.headers.delete('cookie')
      if (!event || !h3) return

      h3.setResponseHeader(event, 'cache-control', 'private, no-store')
      if (cookies.size) {
        options.headers.set('cookie', Array.from(cookies, ([name, value]) => `${name}=${value}`).join('; '))
      }
    },
    onResponse({ response }) {
      if (!event || !h3) return

      for (const cookie of response.headers.getSetCookie()) {
        h3.appendResponseHeader(event, 'set-cookie', cookie)
        updateCookies(cookies, cookie)
      }
    },
  })

  function getCsrfToken() {
    const token = (event ? cookies : parseCookies(document.cookie)).get(CSRF_COOKIE)
    return token ? decodeURIComponent(token) : undefined
  }

  function send<T>(path: string, options: HttpOptions, csrf?: string) {
    const headers = new Headers(options.headers)
    headers.delete('x-xsrf-token')
    if (csrf) {
      headers.set('x-xsrf-token', csrf)
    }

    return client<T>(baseURL.origin + basePath + path.slice(1), {
      method: options.method,
      query: options.query,
      body: options.body,
      signal: options.signal,
      timeout: options.timeout,
      headers,
    })
  }

  async function requireCsrf() {
    const existing = getCsrfToken()
    if (existing) return existing

    csrfRequest ??= send<void>(CSRF_ENDPOINT, { method: 'GET', timeout: 10_000 })
      .finally(() => { csrfRequest = undefined })
    await csrfRequest

    const token = getCsrfToken()
    if (!token) throw new Error(`Missing ${CSRF_COOKIE} cookie after ${CSRF_ENDPOINT}`)
    return token
  }

  async function execute<T>(path: string, options: HttpOptions) {
    options.signal?.throwIfAborted()
    const method = normalizeMethod(options.method)
    const csrf = SAFE_METHODS.has(method) ? undefined : await requireCsrf()
    options.signal?.throwIfAborted()
    return send<T>(path, { ...options, method }, csrf)
  }

  async function http<T>(path: string, options: HttpOptions = {}): Promise<T> {
    if (!path.startsWith('/') || path.startsWith('//') || path.includes('\\')) {
      throw new TypeError('Expected an API path such as /auth/login')
    }
    const url = new URL(basePath + path.slice(1), baseURL.origin)
    if (url.origin !== baseURL.origin || !url.pathname.startsWith(basePath)) {
      throw new TypeError('The request path must stay within the configured API')
    }

    const route = '/' + url.pathname.slice(basePath.length)
    const requestPath = route + url.search
    const canRefresh = options.refreshOn401 !== false && !route.startsWith('/auth/')
    options.signal?.throwIfAborted()

    const method = normalizeMethod(options.method)
    const csrf = SAFE_METHODS.has(method) ? undefined : await requireCsrf()
    options.signal?.throwIfAborted()
    const requestSession = session

    try {
      return await send<T>(requestPath, { ...options, method }, csrf)
    } catch (error) {
      if (!canRefresh || (error as { response?: Response }).response?.status !== 401) throw error
    }

    options.signal?.throwIfAborted()
    
    requestSession.refresh ??= execute<void>(REFRESH_ENDPOINT, { method: 'POST', timeout: 10_000 })
      .finally(() => { session = {} })

    await requestSession.refresh

    return execute<T>(requestPath, options)
  }

  const api = Object.assign(http, {
    get<T>(path: string, options?: BodyOptions) {
      return http<T>(path, { ...options, method: 'GET' })
    },
    post<T>(path: string, body?: HttpOptions['body'], options?: BodyOptions) {
      return http<T>(path, { ...options, method: 'POST', body })
    },
    put<T>(path: string, body?: HttpOptions['body'], options?: BodyOptions) {
      return http<T>(path, { ...options, method: 'PUT', body })
    },
    patch<T>(path: string, body?: HttpOptions['body'], options?: BodyOptions) {
      return http<T>(path, { ...options, method: 'PATCH', body })
    },
    delete<T>(path: string, options?: MethodOptions) {
      return http<T>(path, { ...options, method: 'DELETE' })
    },
  })

  return { provide: { api } }
})
