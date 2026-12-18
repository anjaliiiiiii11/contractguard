import { Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './AuthContext'
import { LoginPage, RegisterPage } from '../features/auth/AuthPages'
import { WorkspacePage } from '../features/workspace/WorkspacePage'
import { ProjectDetailsPage } from '../features/projects/ProjectDetailsPage'

function ApplicationRoutes() {
  const { user, loading } = useAuth()
  if (loading) return <main className="center-state" role="status">Restoring your secure session…</main>
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" replace /> : <LoginPage />} />
      <Route path="/register" element={user ? <Navigate to="/" replace /> : <RegisterPage />} />
      <Route path="/" element={user ? <WorkspacePage /> : <Navigate to="/login" replace />} />
      <Route path="/projects/:projectId" element={user ? <ProjectDetailsPage /> : <Navigate to="/login" replace />} />
      <Route path="*" element={<Navigate to={user ? '/' : '/login'} replace />} />
    </Routes>
  )
}

export default function App() { return <AuthProvider><ApplicationRoutes /></AuthProvider> }
