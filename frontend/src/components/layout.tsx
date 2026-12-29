import { LogOut } from 'lucide-react'
import { NavLink, Outlet } from 'react-router-dom'
import { ThemeToggle } from '@/components/theme-toggle'
import { Button } from '@/components/ui/button'
import { api } from '@/lib/api'
import { clearSession, useUser } from '@/lib/session'

const linkClass = ({ isActive }: { isActive: boolean }) =>
  isActive ? 'font-medium' : 'text-muted-foreground hover:text-foreground'

// V2 (V-06): on révoque le jeton côté serveur, puis on vide la session locale
async function logout() {
  try {
    await api.logout()
  } catch {
    // Même si l'appel échoue, on efface la session locale
  }
  clearSession()
}

export function Layout() {
  const user = useUser()
  return (
    <div className="min-h-svh">
      <header className="border-b">
        <div className="mx-auto flex max-w-5xl flex-wrap items-center gap-x-5 gap-y-2 px-4 py-3 text-sm">
          <span className="text-base font-semibold">Secure Docs</span>
          <nav className="flex gap-4">
            <NavLink to="/documents" className={linkClass}>
              Documents
            </NavLink>
            {user?.role === 'ADMIN' && (
              <NavLink to="/users" className={linkClass}>
                Utilisateurs
              </NavLink>
            )}
          </nav>
          <div className="ml-auto flex items-center gap-2">
            <span className="hidden text-muted-foreground sm:inline">{user?.email}</span>
            <ThemeToggle />
            <Button variant="outline" onClick={logout}>
              <LogOut /> Déconnexion
            </Button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-4 py-8">
        <Outlet />
      </main>
    </div>
  )
}
