import { type FormEvent, useState } from 'react'
import { ErrorAlert } from '@/components/error-alert'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import { api, type Doc } from '@/lib/api'

type Props = { doc?: Doc; onClose: () => void; onSaved: (doc: Doc) => void }

/** Creates a document, or edits `doc` when it is given. */
export function DocumentDialog({ doc, onClose, onSaved }: Props) {
  const [title, setTitle] = useState(doc?.title ?? '')
  const [content, setContent] = useState(doc?.content ?? '')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    if (!title.trim() || !content.trim()) {
      setError('Le titre et le contenu sont obligatoires.')
      return
    }
    setSaving(true)
    setError('')
    try {
      const input = { title: title.trim(), content }
      onSaved(doc ? await api.updateDoc(doc.id, input) : await api.createDoc(input))
    } catch (e) {
      setError((e as Error).message)
      setSaving(false)
    }
  }

  return (
    <Dialog open onOpenChange={(open) => !open && !saving && onClose()}>
      <DialogContent className="sm:max-w-lg">
        <form onSubmit={submit} className="grid gap-4">
          <DialogHeader>
            <DialogTitle>{doc ? 'Modifier le document' : 'Nouveau document'}</DialogTitle>
          </DialogHeader>
          <ErrorAlert message={error} />
          <div className="grid gap-2">
            <Label htmlFor="title">Titre</Label>
            <Input id="title" maxLength={200} required value={title} onChange={(e) => setTitle(e.target.value)} />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="content">Contenu</Label>
            <Textarea
              id="content"
              className="max-h-[50svh] min-h-40"
              maxLength={10000}
              required
              value={content}
              onChange={(e) => setContent(e.target.value)}
            />
          </div>
          <DialogFooter>
            <Button type="button" variant="outline" disabled={saving} onClick={onClose}>
              Annuler
            </Button>
            <Button type="submit" disabled={saving}>
              {saving ? 'Enregistrement…' : 'Enregistrer'}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
