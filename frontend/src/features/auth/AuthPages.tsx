import { useState, type FormEvent, type ReactNode } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../app/AuthContext'
import { authApi, errorMessage } from '../../lib/api'

export function LoginForm({ onSubmit, error }: { onSubmit(email: string, password: string): Promise<void>; error?: string }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState('')
  async function submit(event: FormEvent) {
    event.preventDefault()
    setFormError('')
    setSubmitting(true)
    try { await onSubmit(email, password) }
    catch (failure) { setFormError(error ?? errorMessage(failure)) }
    finally { setSubmitting(false) }
  }
  return (
    <form className="auth-form" onSubmit={submit}>
      <label>Email address<input type="email" autoComplete="email" required maxLength={255} value={email} onChange={e => setEmail(e.target.value)} /></label>
      <label>Password<input type="password" autoComplete="current-password" required value={password} onChange={e => setPassword(e.target.value)} /></label>
      {(formError || error) && <p className="form-error" role="alert">{formError || error}</p>}
      <button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'Signing in…' : 'Sign in'}</button>
    </form>
  )
}

export function RegistrationForm({ onSubmit }: { onSubmit(input: { fullName: string; email: string; password: string; passwordConfirmation: string }): Promise<void> }) {
  const [form, setForm] = useState({ fullName: '', email: '', password: '', passwordConfirmation: '' })
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  async function submit(event: FormEvent) {
    event.preventDefault()
    setError('')
    if (form.password.length < 12) { setError('Use a password with at least 12 characters.'); return }
    if (form.password !== form.passwordConfirmation) { setError('Password confirmation does not match.'); return }
    setSubmitting(true)
    try { await onSubmit(form) }
    catch (failure) { setError(errorMessage(failure)) }
    finally { setSubmitting(false) }
  }
  return (
    <form className="auth-form" onSubmit={submit}>
      <label>Full name<input autoComplete="name" required minLength={2} maxLength={150} value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} /></label>
      <label>Email address<input type="email" autoComplete="email" required maxLength={255} value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></label>
      <label>Password<input type="password" autoComplete="new-password" required minLength={12} maxLength={72} value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /><small>Use at least 12 characters.</small></label>
      <label>Confirm password<input type="password" autoComplete="new-password" required minLength={12} maxLength={72} value={form.passwordConfirmation} onChange={e => setForm({ ...form, passwordConfirmation: e.target.value })} /></label>
      {error && <p className="form-error" role="alert">{error}</p>}
      <button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'Creating account…' : 'Create account'}</button>
    </form>
  )
}

function AuthLayout({ title, intro, children, footer }: { title: string; intro: string; children: ReactNode; footer: ReactNode }) {
  return <main className="auth-page min-h-screen">
    <header className="brand-row"><span className="brand-mark">CG</span><span>ContractGuard</span></header>
    <section className="auth-card"><p className="eyebrow">API COMPATIBILITY INTELLIGENCE</p><h1>{title}</h1><p className="auth-intro">{intro}</p>{children}<div className="auth-footer">{footer}</div></section>
    <footer>Contract changes, made clear.</footer>
  </main>
}

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  return <AuthLayout title="Welcome back" intro="Sign in to manage your API contracts." footer={<>New to ContractGuard? <Link to="/register">Create an account</Link></>}>
    <LoginForm onSubmit={async (email, password) => { await login(email, password); navigate('/', { replace: true }) }} />
  </AuthLayout>
}

export function RegisterPage() {
  const navigate = useNavigate()
  return <AuthLayout title="Create your account" intro="Start tracking API changes with your team." footer={<>Already have an account? <Link to="/login">Sign in</Link></>}>
    <RegistrationForm onSubmit={async input => { await authApi.register(input); navigate('/login', { replace: true }) }} />
  </AuthLayout>
}
