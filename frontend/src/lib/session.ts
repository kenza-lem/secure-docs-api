import { useSyncExternalStore } from 'react'
import type { User } from './api'

type Session = { token: string; user: User }

// sessionStorage: survives a page reload, erased when the tab is closed
const KEY = 'secure-docs-session'
const listeners = new Set<() => void>()
let current = read()

function read(): Session | null {
  try {
    const session = JSON.parse(sessionStorage.getItem(KEY) ?? 'null')
    return session?.token && session?.user ? session : null
  } catch {
    return null
  }
}

function set(session: Session | null) {
  current = session
  if (session) sessionStorage.setItem(KEY, JSON.stringify(session))
  else sessionStorage.removeItem(KEY)
  listeners.forEach((listener) => listener())
}

export const saveSession = (session: Session) => set(session)
export const clearSession = () => set(null)
export const getToken = () => current?.token

function subscribe(listener: () => void) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

/** The signed-in user, or null. Only drives the display: access control is the API's job. */
export function useUser(): User | null {
  return useSyncExternalStore(subscribe, () => current)?.user ?? null
}
