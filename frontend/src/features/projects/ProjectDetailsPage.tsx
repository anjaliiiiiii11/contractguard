import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../../app/AuthContext'
import { errorMessage, projectApi } from '../../lib/api'

export function ProjectDetailsPage() {
  const { projectId } = useParams()
  const { user } = useAuth()
  const id = Number(projectId)
  const navigate = useNavigate()
  const client = useQueryClient()
  const project = useQuery({ queryKey: ['project', id], queryFn: () => projectApi.get(id), enabled: Number.isSafeInteger(id) && id > 0 })
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [message, setMessage] = useState('')
  const role = user?.organizations.find(item => item.organizationId === project.data?.organizationId)?.role
  const canManage = role === 'OWNER' || role === 'ADMIN'
  useEffect(() => {
    if (project.data) { setName(project.data.name); setDescription(project.data.description ?? '') }
  }, [project.data])

  const update = useMutation({
    mutationFn: () => projectApi.update(id, name, description),
    onSuccess: async data => { setMessage('Project updated.'); await client.setQueryData(['project', id], data); await client.invalidateQueries({ queryKey: ['projects', data.organizationId] }) },
    onError: error => setMessage(errorMessage(error)),
  })
  const remove = useMutation({
    mutationFn: () => projectApi.remove(id),
    onSuccess: async () => { await client.invalidateQueries({ queryKey: ['projects'] }); navigate('/', { replace: true }) },
    onError: error => setMessage(errorMessage(error)),
  })
  function submit(event: FormEvent) { event.preventDefault(); setMessage(''); update.mutate() }

  if (project.isLoading) return <main className="center-state min-h-screen" role="status">Loading project…</main>
  if (project.isError || !project.data) return <main className="center-state min-h-screen"><p className="form-error">{project.error ? errorMessage(project.error) : 'Project not found.'}</p><Link to="/">Back to projects</Link></main>
  return <main className="workspace-shell single-page min-h-screen">
    <aside className="sidebar"><Link className="brand-row" to="/"><span className="brand-mark">CG</span><span>ContractGuard</span></Link><nav><Link className="nav-item active" to="/">Projects</Link></nav></aside>
    <section className="workspace-main">
      <Link className="back-link" to="/">← All projects</Link>
      <header className="workspace-header project-detail-header"><div><p className="eyebrow">PROJECT DETAILS</p><h1>{project.data.name}</h1></div><span className="role-chip">Version {project.data.version}</span></header>
      <section className="panel detail-panel">
        <p className="eyebrow">GENERAL</p>
        {canManage ? <form className="workspace-form" onSubmit={submit}>
          <label>Project name<input required maxLength={150} value={name} onChange={event => setName(event.target.value)} /></label>
          <label>Description <span className="optional">Optional</span><textarea rows={4} maxLength={5000} value={description} onChange={event => setDescription(event.target.value)} /></label>
          {message && <p className={update.isError ? 'form-error' : 'success-message'} role="status">{message}</p>}
          <button className="primary-button" disabled={update.isPending}>{update.isPending ? 'Saving…' : 'Save changes'}</button>
        </form> : <p className="empty-state">You have read-only access to this project.</p>}
        {canManage && <div className="danger-zone"><div><strong>Delete project</strong><p>Remove this project from the organization.</p></div><button className="danger-button" disabled={remove.isPending} onClick={() => {
          if (window.confirm(`Delete ${project.data.name}?`)) remove.mutate()
        }}>{remove.isPending ? 'Deleting…' : 'Delete project'}</button></div>}
      </section>
    </section>
  </main>
}
