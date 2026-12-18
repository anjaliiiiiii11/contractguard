import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi, refreshSession, setAccessToken, type UserProfile } from '../lib/api'

interface AuthContextValue {
  user: UserProfile | null
  loading: boolean
  login(email: string, password: string): Promise<void>
  logout(): Promise<void>
  reloadProfile(): Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    refreshSession().then(session => {
      if (active) setUser(session?.user ?? null)
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const session = await authApi.login(email, password)
    setUser(session.user)
  }, [])

  const logout = useCallback(async () => {
    try { await authApi.logout() }
    finally { setAccessToken(null); setUser(null) }
  }, [])

  const reloadProfile = useCallback(async () => { setUser(await authApi.me()) }, [])
  const value = useMemo(() => ({ user, loading, login, logout, reloadProfile }), [user, loading, login, logout, reloadProfile])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
