import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios'

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export interface ApiError {
  success: false
  message: string
  errorCode: string
  details: string[]
  timestamp: string
}

export interface Membership {
  organizationId: number
  organizationName: string
  role: 'OWNER' | 'ADMIN' | 'DEVELOPER' | 'VIEWER'
}

export interface UserProfile {
  id: number
  fullName: string
  email: string
  organizations: Membership[]
}

export interface AuthSession {
  accessToken: string
  expiresIn: number
  user: UserProfile
}

export interface Organization {
  id: number
  name: string
  description: string | null
  role: Membership['role']
  createdAt: string
}

export interface Project {
  id: number
  organizationId: number
  name: string
  description: string | null
  version: number
  createdAt: string
  updatedAt: string
}

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api/v1'
export const api = axios.create({ baseURL, withCredentials: true })

let accessToken: string | null = null
let refreshInFlight: Promise<AuthSession | null> | null = null
export function setAccessToken(value: string | null) { accessToken = value }

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
  return config
})

export async function refreshSession(): Promise<AuthSession | null> {
  if (!refreshInFlight) {
    refreshInFlight = axios.post<ApiResponse<AuthSession>>(`${baseURL}/auth/refresh`, {}, {
      withCredentials: true,
      headers: { 'X-ContractGuard-Refresh': '1' },
    }).then(({ data }) => {
      setAccessToken(data.data.accessToken)
      return data.data
    }).catch(() => {
      setAccessToken(null)
      return null
    }).finally(() => { refreshInFlight = null })
  }
  return refreshInFlight
}

api.interceptors.response.use(response => response, async (error: AxiosError<ApiError>) => {
  const config = error.config as (InternalAxiosRequestConfig & { _retried?: boolean }) | undefined
  if (error.response?.status === 401 && config && !config._retried && !config.url?.includes('/auth/')) {
    config._retried = true
    const session = await refreshSession()
    if (session) {
      config.headers.Authorization = `Bearer ${session.accessToken}`
      return api.request(config)
    }
  }
  return Promise.reject(error)
})

export function errorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiError>(error)) return error.response?.data?.message ?? 'The request could not be completed.'
  if (error && typeof error === 'object' && 'response' in error) {
    const response = (error as { response?: { data?: { message?: unknown } } }).response
    if (typeof response?.data?.message === 'string') return response.data.message
  }
  if (error instanceof Error && error.message) return error.message
  return 'The request could not be completed.'
}

export const authApi = {
  async register(input: { fullName: string; email: string; password: string; passwordConfirmation: string }) {
    return api.post<ApiResponse<{ id: number; fullName: string; email: string }>>('/auth/register', input)
  },
  async login(email: string, password: string) {
    const { data } = await api.post<ApiResponse<AuthSession>>('/auth/login', { email, password })
    setAccessToken(data.data.accessToken)
    return data.data
  },
  async logout() {
    try { await api.post('/auth/logout', {}, { headers: { 'X-ContractGuard-Refresh': '1' } }) }
    finally { setAccessToken(null) }
  },
  async me() {
    const { data } = await api.get<ApiResponse<UserProfile>>('/auth/me')
    return data.data
  },
}

export const organizationApi = {
  async list() { return (await api.get<ApiResponse<Organization[]>>('/organizations')).data.data },
  async create(name: string, description: string) {
    return (await api.post<ApiResponse<Organization>>('/organizations', { name, description })).data.data
  },
}

export const projectApi = {
  async list(organizationId: number) {
    return (await api.get<ApiResponse<Project[]>>('/projects', { params: { organizationId } })).data.data
  },
  async get(projectId: number) { return (await api.get<ApiResponse<Project>>(`/projects/${projectId}`)).data.data },
  async create(organizationId: number, name: string, description: string) {
    return (await api.post<ApiResponse<Project>>('/projects', { organizationId, name, description })).data.data
  },
  async update(projectId: number, name: string, description: string) {
    return (await api.put<ApiResponse<Project>>(`/projects/${projectId}`, { name, description })).data.data
  },
  async remove(projectId: number) { await api.delete(`/projects/${projectId}`) },
}
