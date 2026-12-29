import { type FormEvent, useState } from 'react'
import { Link } from 'react-router-dom'
import { ErrorAlert } from '@/components/error-alert'
import { ThemeToggle } from '@/components/theme-toggle'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { api, ApiError } from '@/lib/api'
import { saveSession } from '@/lib/session'

function errorMessage(error: unknown) {
  const status = error instanceof ApiError ? error.status : undefined
  if (status === 401) return 'E-mail ou mot de passe incorrect.'
  if (status === 409) return 'Un compte existe déjà avec cet e-mail.'
  return (error as Error).message
}

export function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const isRegister = mode === 'register'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    // BCrypt only accepts 72 bytes, and an accented letter takes two
    if (isRegister && new TextEncoder().encode(password).length > 72) {
      setError('Le mot de passe est trop long.')
      return
    }
    setBusy(true)
    setError('')
    try {
      if (isRegister) await api.register(email, password)
      // Saving the session redirects to the documents (see App)
      saveSession(await api.login(email, password))
    } catch (e) {
      setError(errorMessage(e))
      setBusy(false)
    }
  }

  return (
    <main className="relative grid min-h-svh place-items-center px-4">
      <div className="absolute top-3 right-3">
        <ThemeToggle />
      </div>
      <Card className="w-full max-w-sm">
        <CardHeader>
          <CardTitle>
            <h1 className="text-lg">{isRegister ? 'Créer un compte' : 'Connexion'}</h1>
          </CardTitle>
          <CardDescription>Secure Docs, vos documents confidentiels</CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={submit} className="grid gap-4">
            <ErrorAlert message={error} />
            <div className="grid gap-2">
              <Label htmlFor="email">E-mail</Label>
              <Input
                id="email"
                type="email"
                autoComplete="username"
                maxLength={255}
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
            <div className="grid gap-2">
              <Label htmlFor="password">Mot de passe</Label>
              <Input
                id="password"
                type="password"
                autoComplete={isRegister ? 'new-password' : 'current-password'}
                minLength={isRegister ? 8 : undefined}
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
              {isRegister && <p className="text-xs text-muted-foreground">8 caractères minimum</p>}
            </div>
            <Button type="submit" disabled={busy}>
              {isRegister ? "S'inscrire" : 'Se connecter'}
            </Button>
            <p className="text-center text-sm text-muted-foreground">
              {isRegister ? 'Déjà un compte ?' : 'Pas encore de compte ?'}{' '}
              <Link className="text-foreground underline underline-offset-4" to={isRegister ? '/login' : '/register'}>
                {isRegister ? 'Se connecter' : "S'inscrire"}
              </Link>
            </p>
          </form>
        </CardContent>
      </Card>
    </main>
  )
}
