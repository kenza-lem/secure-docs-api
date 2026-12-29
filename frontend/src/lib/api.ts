import { clearSession, getToken } from './session'

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8082'

export type User = { id: number; email: string; role: 'USER' | 'ADMIN' }
export type Doc = {
  id: number
  title: string
  content: string
  owner: string
  createdAt: string
  updatedAt: string
}
export type DocInput = { title: string; content: string }

export class ApiError extends Error {
  readonly status: number

  constructor(status: number) {
    super(messageFor(status))
    this.status = status
  }
}

// The API's own error text is never displayed: it can contain stack traces and SQL
function messageFor(status: number) {
  switch (status) {
    case 0:
      return "Impossible de joindre l'API. Vérifiez qu'elle est démarrée."
    case 400:
      return 'Certains champs ne sont pas valides.'
    case 401:
      return 'Votre session a expiré. Reconnectez-vous.'
    case 403:
      return "Vous n'avez pas accès à cette page."
    case 404:
      return "Ce document n'existe pas ou a été supprimé."
    default:
      return 'Le serveur a rencontré une erreur.'
  }
}

async function request<T>(method: string, path: string, body?: unknown, signal?: AbortSignal): Promise<T> {
  const token = getToken()
  const headers: Record<string, string> = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`

  let response: Response
  try {
    response = await fetch(API_URL + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      signal,
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new ApiError(0)
  }

  if (!response.ok) {
    // A rejected token ends the session; a failed login has no token yet
    if (response.status === 401 && token) clearSession()
    throw new ApiError(response.status)
  }
  return response.status === 204 ? (undefined as T) : response.json()
}

export const api = {
  // V2 (V-09): l'inscription renvoie seulement l'e-mail, identique que le compte existe ou non
  register: (email: string, password: string) =>
    request<{ email: string }>('POST', '/api/auth/register', { email, password }),
  login: (email: string, password: string) =>
    request<{ token: string; user: User }>('POST', '/api/auth/login', { email, password }),
  // V2 (V-06): la deconnexion revoque le jeton cote serveur
  logout: () => request<void>('POST', '/api/auth/logout'),
  listDocs: (query: string, signal?: AbortSignal) =>
    request<Doc[]>(
      'GET',
      '/api/resources' + (query.trim() ? `?${new URLSearchParams({ q: query.trim() })}` : ''),
      undefined,
      signal,
    ),
  getDoc: (id: string, signal?: AbortSignal) =>
    request<Doc>('GET', `/api/resources/${encodeURIComponent(id)}`, undefined, signal),
  createDoc: (doc: DocInput) => request<Doc>('POST', '/api/resources', doc),
  updateDoc: (id: number, doc: DocInput) => request<Doc>('PUT', `/api/resources/${id}`, doc),
  deleteDoc: (id: number) => request<void>('DELETE', `/api/resources/${id}`),
  listUsers: (signal?: AbortSignal) => request<User[]>('GET', '/api/admin/users', undefined, signal),
}
