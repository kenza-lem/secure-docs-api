import { useEffect, useState } from 'react'
import { ErrorAlert } from '@/components/error-alert'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { api, type User } from '@/lib/api'

export function UsersPage() {
  const [users, setUsers] = useState<User[] | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    api.listUsers(controller.signal).then(
      (found) => !controller.signal.aborted && setUsers(found),
      (e: Error) => !controller.signal.aborted && setError(e.message),
    )
    return () => controller.abort()
  }, [])

  return (
    <div className="grid gap-6">
      <h1 className="text-2xl font-semibold">Utilisateurs</h1>
      <ErrorAlert message={error} />
      {!users && !error && <p className="text-muted-foreground">Chargement…</p>}
      {users && (
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>N°</TableHead>
              <TableHead>E-mail</TableHead>
              <TableHead>Rôle</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {users.map((user) => (
              <TableRow key={user.id}>
                <TableCell>{user.id}</TableCell>
                <TableCell>{user.email}</TableCell>
                <TableCell>{user.role === 'ADMIN' ? 'Administrateur' : 'Utilisateur'}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      )}
    </div>
  )
}
