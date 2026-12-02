import { QueryClient, useQuery } from '@tanstack/react-query'
import type { User } from './types'

interface TokenPair {
  accessToken: string
  refreshToken: string
  accessTokenExpiresIn: number
}

interface Problem {
  detail?: string
  message?: string
}

export class ApiError extends Error {
  constructor(public readonly status: number, message: string) {
    super(message)
  }
}

const errors: Record<number, string> = {
  400: 'Проверьте введённые данные.',
  401: 'Сеанс завершён. Войдите снова.',
  403: 'У вас нет доступа к этому действию.',
  404: 'Запись не найдена.',
  409: 'Действие конфликтует с текущими данными.',
  413: 'Файл превышает допустимый размер.',
}

const storageKey = 'fitness-club.refresh.v1'
let refreshToken = sessionStorage.getItem(storageKey)
let accessToken: string | null = null
let expiresAt = 0
let generation = 0
let pendingRefresh: Promise<string> | undefined

export const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: false, staleTime: 15_000, refetchOnWindowFocus: false } },
})

function storeTokens(tokens: TokenPair) {
  accessToken = tokens.accessToken
  expiresAt = Date.now() + tokens.accessTokenExpiresIn * 1000
  refreshToken = tokens.refreshToken
  sessionStorage.setItem(storageKey, refreshToken)
}

function clearTokens() {
  generation += 1
  pendingRefresh = undefined
  accessToken = null
  expiresAt = 0
  refreshToken = null
  sessionStorage.removeItem(storageKey)
}

function expireSession() {
  clearTokens()
  queryClient.removeQueries({ predicate: (query) => query.queryKey[0] !== 'session' })
  queryClient.setQueryData(['session'], null)
}

async function ensureOk(response: Response) {
  if (response.ok) return response
  const body: Problem | null = await response.json().catch(() => null)
  const detail = response.status < 500 && (body?.detail || body?.message)
  throw new ApiError(response.status, detail || errors[response.status] || 'Сервис временно недоступен. Повторите попытку.')
}

function authRequest(path: string, body: object) {
  return fetch('/api/auth/' + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
    cache: 'no-store',
  }).then(ensureOk)
}

function renew(): Promise<string> {
  if (pendingRefresh) return pendingRefresh
  if (!refreshToken) return Promise.reject(new ApiError(401, errors[401]))

  const currentGeneration = generation
  const request = authRequest('refresh', { refreshToken })
    .then((response) => response.json() as Promise<TokenPair>)
    .then((tokens) => {
      if (currentGeneration !== generation) throw new DOMException('Session changed', 'AbortError')
      storeTokens(tokens)
      return tokens.accessToken
    })
    .catch((error: unknown) => {
      if (currentGeneration === generation && error instanceof ApiError && [401, 403].includes(error.status)) {
        expireSession()
      }
      throw error
    })
    .finally(() => {
      if (pendingRefresh === request) pendingRefresh = undefined
    })
  pendingRefresh = request
  return request
}

async function send(path: string, init: RequestInit = {}): Promise<Response> {
  const requestGeneration = generation
  const token = accessToken && expiresAt > Date.now() + 5000 ? accessToken : await renew()
  const headers = new Headers(init.headers)
  const assertCurrentSession = () => {
    if (requestGeneration !== generation) throw new DOMException('Session changed', 'AbortError')
  }
  const sendWithToken = async (bearer: string) => {
    assertCurrentSession()
    headers.set('Authorization', 'Bearer ' + bearer)
    const response = await fetch('/api' + path, { ...init, headers })
    assertCurrentSession()
    return response
  }

  let response = await sendWithToken(token)
  if (response.status === 401) {
    const next = accessToken && accessToken !== token ? accessToken : await renew()
    response = await sendWithToken(next)
    if (response.status === 401 && requestGeneration === generation) expireSession()
  }
  return ensureOk(response)
}

export async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await send(path, init)
  return response.status === 204 ? undefined as T : response.json() as Promise<T>
}

export async function download(path: string, filename: string) {
  const response = await send(path)
  const url = URL.createObjectURL(await response.blob())
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  window.setTimeout(() => URL.revokeObjectURL(url), 1000)
}

export function useApi<T>(path: string | null) {
  return useQuery({
    queryKey: ['api', path],
    queryFn: ({ signal }) => api<T>(path!, { signal }),
    enabled: path !== null,
  })
}

export function json(method: string, data?: object): RequestInit {
  return data === undefined ? { method } : {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  }
}

export function endpoint(path: string, filters: Record<string, string | number | undefined>) {
  const params = new URLSearchParams()
  for (const [name, value] of Object.entries(filters)) {
    if (value !== '' && value !== undefined) params.set(name, String(value))
  }
  const query = params.toString()
  return query ? path + '?' + query : path
}

export async function getSession(): Promise<User | null> {
  if (!refreshToken) return null
  try {
    return await api<User>('/auth/me')
  } catch (error) {
    if (!refreshToken) return null
    throw error
  }
}

export async function login(username: string, password: string) {
  const response = await authRequest('login', { username, password })
  const tokens: TokenPair = await response.json()
  clearTokens()
  storeTokens(tokens)
  try {
    const user = await api<User>('/auth/me')
    queryClient.setQueryData(['session'], user)
    return user
  } catch (error) {
    expireSession()
    throw error
  }
}

export async function logout() {
  if (pendingRefresh) await pendingRefresh.catch(() => undefined)
  const token = refreshToken
  expireSession()
  if (token) await authRequest('logout', { refreshToken: token })
}

export function errorText(error: unknown) {
  return error instanceof ApiError ? error.message : 'Не удалось связаться с сервисом. Повторите попытку.'
}
