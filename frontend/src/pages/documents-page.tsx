import { Eye, Pencil, Plus, Trash2 } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { DeleteDialog } from '@/components/delete-dialog'
import { DocumentDialog } from '@/components/document-dialog'
import { ErrorAlert } from '@/components/error-alert'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { api, type Doc } from '@/lib/api'
import { formatDate } from '@/lib/format'
import { useUser } from '@/lib/session'

export function DocumentsPage() {
  const isAdmin = useUser()?.role === 'ADMIN'
  const navigate = useNavigate()
  const [query, setQuery] = useState('')
  const [docs, setDocs] = useState<Doc[] | null>(null)
  const [error, setError] = useState('')
  const [reload, setReload] = useState(0)
  const [editing, setEditing] = useState<Doc | 'new' | null>(null)
  const [deleting, setDeleting] = useState<Doc | null>(null)

  useEffect(() => {
    const controller = new AbortController()
    // Wait for a pause in typing before searching
    const timer = setTimeout(
      async () => {
        try {
          const found = await api.listDocs(query, controller.signal)
          if (controller.signal.aborted) return
          setDocs(found)
          setError('')
        } catch (e) {
          if (controller.signal.aborted) return
          setDocs(null)
          setError((e as Error).message)
        }
      },
      query ? 300 : 0,
    )
    return () => {
      clearTimeout(timer)
      controller.abort()
    }
  }, [query, reload])

  function refresh() {
    setEditing(null)
    setDeleting(null)
    setReload((n) => n + 1)
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-semibold">{isAdmin ? 'Tous les documents' : 'Mes documents'}</h1>
        <Button onClick={() => setEditing('new')}>
          <Plus /> Nouveau document
        </Button>
      </div>

      <div className="grid gap-1.5">
        <Input
          type="search"
          aria-label="Rechercher un document"
          placeholder="Rechercher dans le titre ou le contenu"
          className="max-w-sm"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        {isAdmin && (
          <p className="text-xs text-muted-foreground">La recherche porte uniquement sur vos propres documents.</p>
        )}
      </div>

      <ErrorAlert message={error} />
      {!docs && !error && <p className="text-muted-foreground">Chargement…</p>}
      {docs?.length === 0 && (
        <p className="text-muted-foreground">
          {query.trim() ? 'Aucun document ne correspond à cette recherche.' : "Vous n'avez pas encore de document."}
        </p>
      )}
      {docs && docs.length > 0 && (
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Titre</TableHead>
              {isAdmin && <TableHead>Propriétaire</TableHead>}
              <TableHead className="hidden sm:table-cell">Modifié le</TableHead>
              <TableHead className="text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {docs.map((doc) => (
              <TableRow key={doc.id}>
                <TableCell className="min-w-32 font-medium wrap-anywhere whitespace-normal">{doc.title}</TableCell>
                {isAdmin && <TableCell>{doc.owner}</TableCell>}
                <TableCell className="hidden text-muted-foreground sm:table-cell">{formatDate(doc.updatedAt)}</TableCell>
                <TableCell className="text-right">
                  <Button
                    variant="ghost"
                    size="icon"
                    title="Ouvrir"
                    aria-label={`Ouvrir ${doc.title}`}
                    onClick={() => navigate(`/documents/${doc.id}`)}
                  >
                    <Eye />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon"
                    title="Modifier"
                    aria-label={`Modifier ${doc.title}`}
                    onClick={() => setEditing(doc)}
                  >
                    <Pencil />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon"
                    title="Supprimer"
                    aria-label={`Supprimer ${doc.title}`}
                    onClick={() => setDeleting(doc)}
                  >
                    <Trash2 />
                  </Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      )}

      {editing && (
        <DocumentDialog
          doc={editing === 'new' ? undefined : editing}
          onClose={() => setEditing(null)}
          onSaved={refresh}
        />
      )}
      {deleting && <DeleteDialog doc={deleting} onClose={() => setDeleting(null)} onDeleted={refresh} />}
    </div>
  )
}
