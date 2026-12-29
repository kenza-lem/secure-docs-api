import { ArrowLeft, Pencil, Trash2 } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { DeleteDialog } from '@/components/delete-dialog'
import { DocumentDialog } from '@/components/document-dialog'
import { ErrorAlert } from '@/components/error-alert'
import { Button } from '@/components/ui/button'
import { api, type Doc } from '@/lib/api'
import { formatDate } from '@/lib/format'

export function DocumentPage() {
  const { id = '' } = useParams()
  const navigate = useNavigate()
  const [doc, setDoc] = useState<Doc | null>(null)
  const [error, setError] = useState('')
  const [dialog, setDialog] = useState<'edit' | 'delete' | null>(null)

  useEffect(() => {
    const controller = new AbortController()
    api.getDoc(id, controller.signal).then(
      (found) => !controller.signal.aborted && setDoc(found),
      (e: Error) => !controller.signal.aborted && setError(e.message),
    )
    return () => controller.abort()
  }, [id])

  return (
    <div className="grid gap-6">
      <Link to="/documents" className="flex w-fit items-center gap-1 text-sm text-muted-foreground hover:text-foreground">
        <ArrowLeft className="size-4" /> Retour aux documents
      </Link>
      <ErrorAlert message={error} />
      {!doc && !error && <p className="text-muted-foreground">Chargement…</p>}
      {doc && (
        <article className="grid gap-6">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="min-w-0">
              <h1 className="text-2xl font-semibold wrap-anywhere">{doc.title}</h1>
              <p className="mt-1 text-sm text-muted-foreground">
                {doc.owner}, modifié le {formatDate(doc.updatedAt)}
              </p>
            </div>
            <div className="flex gap-2">
              <Button variant="outline" onClick={() => setDialog('edit')}>
                <Pencil /> Modifier
              </Button>
              <Button variant="destructive" onClick={() => setDialog('delete')}>
                <Trash2 /> Supprimer
              </Button>
            </div>
          </div>
          <p className="leading-relaxed wrap-anywhere whitespace-pre-wrap">{doc.content}</p>
        </article>
      )}
      {doc && dialog === 'edit' && (
        <DocumentDialog
          doc={doc}
          onClose={() => setDialog(null)}
          onSaved={(saved) => {
            setDoc(saved)
            setDialog(null)
          }}
        />
      )}
      {doc && dialog === 'delete' && (
        <DeleteDialog doc={doc} onClose={() => setDialog(null)} onDeleted={() => navigate('/documents')} />
      )}
    </div>
  )
}
