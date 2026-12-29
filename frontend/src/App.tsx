import { Navigate, Route, Routes } from 'react-router-dom'
import { Layout } from '@/components/layout'
import { useUser } from '@/lib/session'
import { AuthPage } from '@/pages/auth-page'
import { DocumentPage } from '@/pages/document-page'
import { DocumentsPage } from '@/pages/documents-page'
import { UsersPage } from '@/pages/users-page'

export default function App() {
  const user = useUser()

  if (!user) {
    return (
      <Routes>
        <Route path="/login" element={<AuthPage key="login" mode="login" />} />
        <Route path="/register" element={<AuthPage key="register" mode="register" />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    )
  }

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/documents" element={<DocumentsPage />} />
        <Route path="/documents/:id" element={<DocumentPage />} />
        {user.role === 'ADMIN' && <Route path="/users" element={<UsersPage />} />}
        <Route path="*" element={<Navigate to="/documents" replace />} />
      </Route>
    </Routes>
  )
}
