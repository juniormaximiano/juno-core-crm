export interface PageResult<T> {
  content: T[]
  number: number
  totalPages: number
  totalElements: number
}

export interface Company {
  idCompany: number
  clientName: string
  companyName: string
  email: string
  phone: string
  activeCompany: boolean
  createdAt: string
}

export interface Contact {
  idContact: number
  name: string
  role: string
  email: string
  phone: string
  active: boolean
  idCompany: number
}

export interface FieldError {
  field: string
  message: string
}

interface ErrorResponse {
  message?: string
  status?: number
  errors?: FieldError[]
}

export class ApiError extends Error {
  readonly status: number
  readonly fields: FieldError[]

  constructor(status: number, message: string, fields: FieldError[] = []) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fields = fields
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`/api${path}`, {
    ...init,
    headers: {
      ...(init?.body ? { 'Content-Type': 'application/json' } : {}),
      ...init?.headers,
    },
  })

  const body = (await response.json().catch(() => ({}))) as ErrorResponse
  if (!response.ok) {
    throw new ApiError(
      response.status,
      body.message ?? 'Não foi possível concluir a solicitação.',
      body.errors ?? [],
    )
  }

  return body as T
}

export function getCompanies(page: number): Promise<PageResult<Company>> {
  return request(`/companies?page=${page}&size=20&sort=companyName,asc`)
}

export function getActiveCompanies(): Promise<Company[]> {
  return request('/companies/active')
}

export function getContacts(page: number): Promise<PageResult<Contact>> {
  return request(`/contacts?page=${page}&size=20&sort=name,asc`)
}

export function createCompany(payload: Omit<Company, 'idCompany' | 'activeCompany' | 'createdAt'>) {
  return request<Company>('/companies', { method: 'POST', body: JSON.stringify(payload) })
}

export function createContact(
  companyId: number,
  payload: Pick<Contact, 'name' | 'role' | 'email' | 'phone'>,
) {
  return request<Contact>(`/contacts/company/${companyId}`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function deactivateCompany(id: number) {
  return request<Company>(`/companies/${id}/deactivate`, { method: 'PATCH' })
}

export function deactivateContact(id: number) {
  return request<Contact>(`/contacts/${id}/deactivate`, { method: 'PATCH' })
}
