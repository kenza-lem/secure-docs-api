import { act, cleanup, render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import App from './App'
import type { Doc, User } from './lib/api'
import { clearSession, saveSession } from './lib/session'

const alice: User = { id: 1, email: 'alice@example.test', role: 'USER' }
const admin: User = { id: 3, email: 'admin@example.test', role: 'ADMIN' }
const PASSWORD = 'fictional-pass'
const date = '2026-01-01T10:00:00Z'

let docs: Doc[]
let calls: { method: string; path: string; body?: unknown; auth?: string }[]
let failWith: number | undefined

/** Minimal in-memory version of the API described in docs/openapi.json. */
async function fakeFetch(url: string, init: RequestInit) {
  const { pathname, search, searchParams } = new URL(url)
  const method = init.method!
  const body = init.body ? JSON.parse(init.body as string) : undefined
  calls.push({ method, path: pathname + search, body, auth: (init.headers as Record<string, string>).Authorization })
  const reply = (status: number, data?: unknown) =>
    new Response(data === undefined ? null : JSON.stringify(data), { status })

  if (failWith) return reply(failWith, { message: 'secret stack trace' })
  if (pathname === '/api/auth/register') return body.email === alice.email ? reply(409) : reply(201, { ...alice, email: body.email })
  if (pathname === '/api/auth/login')
    return body.password === PASSWORD ? reply(200, { token: 'fake', user: { ...alice, email: body.email } }) : reply(401)
  if (pathname === '/api/admin/users') return reply(200, [alice, admin])
  if (pathname === '/api/resources') {
    if (method === 'POST') {
      const doc = { id: 9, owner: alice.email, createdAt: date, updatedAt: date, ...body }
      docs.push(doc)
      return reply(201, doc)
    }
    const q = searchParams.get('q')?.toLowerCase() ?? ''
    return reply(200, docs.filter((d) => d.title.toLowerCase().includes(q)))
  }
  const doc = docs.find((d) => pathname === `/api/resources/${d.id}`)
  if (!doc) return reply(404)
  if (method === 'DELETE') {
    docs = docs.filter((d) => d !== doc)
    return reply(204)
  }
  if (method === 'PUT') Object.assign(doc, body)
  return reply(200, doc)
}

function open(path = '/') {
  render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>,
  )
  return userEvent.setup()
}

beforeEach(() => {
  calls = []
  failWith = undefined
  docs = [
    { id: 1, title: 'Contrat', content: 'Texte fictif', owner: alice.email, createdAt: date, updatedAt: date },
    { id: 2, title: 'Notes', content: 'Autre texte', owner: alice.email, createdAt: date, updatedAt: date },
  ]
  vi.stubGlobal('fetch', vi.fn(fakeFetch))
})

afterEach(() => {
  cleanup()
  act(() => clearSession())
})

async function fillCredentials(user: ReturnType<typeof userEvent.setup>, email: string, password: string) {
  await user.type(screen.getByLabelText('E-mail'), email)
  await user.type(screen.getByLabelText('Mot de passe'), password)
}

test('signs in, sends the token, then signs out', async () => {
  const user = open('/documents')
  await fillCredentials(user, alice.email, PASSWORD)
  await user.click(screen.getByRole('button', { name: 'Se connecter' }))
  expect(await screen.findByText('Contrat')).toBeInTheDocument()
  expect(calls.at(-1)?.auth).toBe('Bearer fake')

  await user.click(screen.getByRole('button', { name: 'Déconnexion' }))
  expect(await screen.findByRole('heading', { name: 'Connexion' })).toBeInTheDocument()
  expect(sessionStorage).toHaveLength(0)
})

test('shows an error when the password is wrong', async () => {
  const user = open('/login')
  await fillCredentials(user, alice.email, 'wrong-password')
  await user.click(screen.getByRole('button', { name: 'Se connecter' }))
  expect(await screen.findByText('E-mail ou mot de passe incorrect.')).toBeInTheDocument()
})

test('registers and opens the new account, or reports a duplicate', async () => {
  const user = open('/register')
  await fillCredentials(user, alice.email, PASSWORD)
  await user.click(screen.getByRole('button', { name: "S'inscrire" }))
  expect(await screen.findByText('Un compte existe déjà avec cet e-mail.')).toBeInTheDocument()

  await user.clear(screen.getByLabelText('E-mail'))
  await user.type(screen.getByLabelText('E-mail'), 'new@example.test')
  await user.click(screen.getByRole('button', { name: "S'inscrire" }))
  expect(await screen.findByRole('heading', { name: 'Mes documents' })).toBeInTheDocument()
})

test('searches with an encoded query', async () => {
  saveSession({ token: 'fake', user: alice })
  const user = open()
  await screen.findByText('Notes')
  await user.type(screen.getByRole('searchbox'), 'contrat & co')
  expect(await screen.findByText(/Aucun document ne correspond/)).toBeInTheDocument()
  expect(calls.at(-1)?.path).toBe('/api/resources?q=contrat+%26+co')

  await user.clear(screen.getByRole('searchbox'))
  await user.type(screen.getByRole('searchbox'), 'contrat')
  // Clearing the field briefly brings the full list back before the new search
  await waitFor(() => expect(calls.at(-1)?.path).toBe('/api/resources?q=contrat'))
  await waitFor(() => expect(screen.queryByText('Notes')).not.toBeInTheDocument())
  expect(screen.getByText('Contrat')).toBeInTheDocument()
})

test('creates, opens, edits and deletes a document', async () => {
  saveSession({ token: 'fake', user: alice })
  const user = open()
  await user.click(screen.getByRole('button', { name: 'Nouveau document' }))
  await user.type(screen.getByLabelText('Titre'), 'Budget')
  await user.type(screen.getByLabelText('Contenu'), 'Montant fictif')
  await user.click(screen.getByRole('button', { name: 'Enregistrer' }))

  await user.click(await screen.findByRole('button', { name: 'Ouvrir Budget' }))
  expect(await screen.findByText('Montant fictif')).toBeInTheDocument()

  await user.click(screen.getByRole('button', { name: 'Modifier' }))
  await user.clear(screen.getByLabelText('Titre'))
  await user.type(screen.getByLabelText('Titre'), 'Budget 2')
  await user.click(screen.getByRole('button', { name: 'Enregistrer' }))
  expect(await screen.findByRole('heading', { name: 'Budget 2' })).toBeInTheDocument()

  await user.click(screen.getByRole('button', { name: 'Supprimer' }))
  await user.click(within(await screen.findByRole('alertdialog')).getByRole('button', { name: 'Supprimer' }))
  expect(await screen.findByText('Contrat')).toBeInTheDocument()
  expect(screen.queryByText('Budget 2')).not.toBeInTheDocument()
})

test('only an administrator can see the users', async () => {
  saveSession({ token: 'fake', user: alice })
  open('/users')
  expect(await screen.findByRole('heading', { name: 'Mes documents' })).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Utilisateurs' })).not.toBeInTheDocument()
  expect(calls.some((c) => c.path === '/api/admin/users')).toBe(false)

  cleanup()
  act(() => saveSession({ token: 'fake', user: admin }))
  const user = open()
  await user.click(screen.getByRole('link', { name: 'Utilisateurs' }))
  expect(await screen.findByText('Administrateur')).toBeInTheDocument()
})

test('a rejected token ends the session', async () => {
  saveSession({ token: 'old', user: alice })
  failWith = 401
  open()
  expect(await screen.findByRole('heading', { name: 'Connexion' })).toBeInTheDocument()
})

test("never displays the API's own error text", async () => {
  saveSession({ token: 'fake', user: alice })
  failWith = 500
  open()
  await waitFor(() => expect(screen.getByText('Le serveur a rencontré une erreur.')).toBeInTheDocument())
  expect(screen.queryByText(/stack trace/)).not.toBeInTheDocument()
})
