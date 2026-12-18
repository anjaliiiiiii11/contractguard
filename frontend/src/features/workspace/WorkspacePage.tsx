import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../../app/AuthContext'
import { errorMessage, organizationApi, projectApi } from '../../lib/api'

export function WorkspacePage() {
  const { user, logout, reloadProfile } = useAuth()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const [showOrganizationForm, setShowOrganizationForm] = useState(false)
  const [organizationName, setOrganizationName] = useState('')
  const [organizationDescription, setOrganizationDescription] = useState('')
  const [projectName, setProjectName] = useState('')
  const [projectDescription, setProjectDescription] = useState('')
  const [formError, setFormError] = useState('')

  const organizations = useQuery({ queryKey: ['organizations'], queryFn: organizationApi.list })
  useEffect(() => {
    if (selectedId === null && organizations.data?.length) setSelectedId(organizations.data[0].id)
  }, [organizations.data, selectedId])
  const selected = organizations.data?.find(org => org.id === selectedId)
  const canManageProjects = selected?.role === 'OWNER' || selected?.role === 'ADMIN'
  const projects = useQuery({ queryKey: ['projects', selectedId], queryFn: () => projectApi.list(selectedId!), enabled: selectedId !== null })

  const createOrganization = useMutation({
    mutationFn: () => organizationApi.create(organizationName, organizationDescription),
    onSuccess: async organization => {
      setOrganizationName(''); setOrganizationDescription(''); setSelectedId(organization.id); setFormError('')
      setShowOrganizationForm(false)
      await Promise.all([queryClient.invalidateQueries({ queryKey: ['organizations'] }), reloadProfile()])
    },
    onError: error => setFormError(errorMessage(error)),
  })
  const createProject = useMutation({
    mutationFn: () => projectApi.create(selectedId!, projectName, projectDescription),
    onSuccess: async () => {
      setProjectName(''); setProjectDescription(''); setFormError('')
      await queryClient.invalidateQueries({ queryKey: ['projects', selectedId] })
    },
    onError: error => setFormError(errorMessage(error)),
  })

  async function submitOrganization(event: FormEvent) {
    event.preventDefault(); setFormError(''); createOrganization.mutate()
  }
  async function submitProject(event: FormEvent) {
    event.preventDefault(); setFormError(''); createProject.mutate()
  }

  return <main className="workspace-shell min-h-screen">
    <aside className="sidebar">
      <div className="brand-row"><span className="brand-mark">CG</span><span>ContractGuard</span></div>
      <nav aria-label="Main navigation"><span className="nav-item active">Projects</span><span className="nav-item muted">APIs <small>Next</small></span></nav>
      <div className="sidebar-user"><span className="avatar">{user?.fullName.slice(0, 1).toUpperCase()}</span><div><strong>{user?.fullName}</strong><small>{user?.email}</small></div></div>
    </aside>
    <section className="workspace-main">
      <header className="workspace-header"><div><p className="eyebrow">WORKSPACE</p><h1>Projects</h1></div><button className="quiet-button" onClick={async () => { await logout(); navigate('/login', { replace: true }) }}>Sign out</button></header>
      <p className="workspace-lead">Organize your APIs into projects and keep access scoped to your organization.</p>

      {organizations.isLoading && <p className="state-message" role="status">Loading organizations…</p>}
      {organizations.isError && <p className="form-error" role="alert">{errorMessage(organizations.error)}</p>}
      {formError && <p className="form-error" role="alert">{formError}</p>}

      {!organizations.isLoading && (!organizations.data?.length || showOrganizationForm) && <section className="panel onboarding-panel">
        <p className="eyebrow">{organizations.data?.length ? 'NEW WORKSPACE' : 'GET STARTED'}</p><h2>Create your organization</h2><p>Organizations keep projects and API data isolated for your team.</p>
        <form className="workspace-form" onSubmit={submitOrganization}>
          <label>Organization name<input required maxLength={150} value={organizationName} onChange={event => setOrganizationName(event.target.value)} /></label>
          <label>Description <span className="optional">Optional</span><textarea maxLength={5000} rows={3} value={organizationDescription} onChange={event => setOrganizationDescription(event.target.value)} /></label>
          <button className="primary-button" disabled={createOrganization.isPending}>{createOrganization.isPending ? 'Creating…' : 'Create organization'}</button>
        </form>
      </section>}

      {!!organizations.data?.length && <>
        <section className="panel organization-panel">
          <div className="section-heading"><div><p className="eyebrow">YOUR ORGANIZATIONS</p><h2>Choose a workspace</h2></div><button className="quiet-button" aria-expanded={showOrganizationForm} onClick={() => setShowOrganizationForm(value => !value)}>New organization</button></div>
          <div className="organization-list">{organizations.data.map(org => <button key={org.id} className={`organization-option ${selectedId === org.id ? 'selected' : ''}`} onClick={() => setSelectedId(org.id)}>
            <span className="org-icon">{org.name.slice(0, 1).toUpperCase()}</span><span className="org-copy"><strong>{org.name}</strong><small>{org.role.toLowerCase()}</small></span><span aria-hidden="true">›</span>
          </button>)}</div>
        </section>

        {selected && <section className="panel projects-panel">
          <div className="section-heading"><div><p className="eyebrow">{selected.name.toUpperCase()}</p><h2>Projects</h2></div><span className="role-chip">{selected.role}</span></div>
          {projects.isLoading && <p className="state-message" role="status">Loading projects…</p>}
          {projects.isError && <p className="form-error" role="alert">{errorMessage(projects.error)}</p>}
          {projects.data?.length === 0 && <p className="empty-state">No projects in this organization yet.</p>}
          {!!projects.data?.length && <div className="project-list">{projects.data.map(project => <Link className="project-row" to={`/projects/${project.id}`} key={project.id}>
            <span className="project-icon">⌘</span><span className="project-copy"><strong>{project.name}</strong><small>{project.description || 'No description'}</small></span><span className="project-arrow">Open project&nbsp; →</span>
          </Link>)}</div>}
          {canManageProjects && <form className="workspace-form create-project-form" onSubmit={submitProject}>
            <h3>Create a project</h3>
            <label>Project name<input required maxLength={150} value={projectName} onChange={event => setProjectName(event.target.value)} /></label>
            <label>Description <span className="optional">Optional</span><textarea rows={2} maxLength={5000} value={projectDescription} onChange={event => setProjectDescription(event.target.value)} /></label>
            <button className="primary-button" disabled={createProject.isPending}>{createProject.isPending ? 'Creating…' : 'Create project'}</button>
          </form>}
        </section>}
      </>}
    </section>
  </main>
}
