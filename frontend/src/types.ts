export type Role = 'ADMIN' | 'MANAGER' | 'TRAINER'

export interface User {
  id: number
  username: string
  email: string
  role: Role
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export interface Page<T> {
  content: T[]
  number: number
  size: number
  totalElements: number
  totalPages: number
}

export interface ClientFields {
  fullName: string
  email: string
  phone: string
  birthDate: string
}

export interface Client extends ClientFields {
  id: number
  clientUuid: string
  clientCode: string
  clientStatus: string
  totalVisits: number
  marketingConsent: boolean
  engagementLevel: string
  archived: boolean
  createdAt: string
  updatedAt: string
  version: number
}

export interface Note {
  id: number
  content: string
  createdAt: string
  updatedAt: string
}

export interface Tag {
  id: number
  name: string
}

export interface MembershipType {
  code: string
  name: string
  description: string | null
  durationMonths: number | null
  active: boolean
}

export interface ApplicationFields {
  clientId: number
  membershipType: string
  status: string
  price: number
  startDate: string
  comment: string | null
}

export interface Application extends ApplicationFields {
  id: number
  clientFullName: string
  membershipTypeName: string
  membershipTypeDescription: string | null
  membershipTypeActive: boolean
  durationMonths: number | null
  createdAt: string | null
}

export interface ClientAnalytics {
  activeClients: number
  archivedClients: number
  activeClientsByStatus: Record<string, number>
  totalVisits: number
  averageVisitsPerActiveClient: number
}

export interface ApplicationAnalytics {
  activeApplications: number
  archivedApplications: number
  applicationsByStatus: Record<string, number>
  applicationsByMembershipType: Record<string, number>
  totalRequestedAmount: number
}

export interface AuditEntry {
  id: number
  username: string
  action: string
  entityType: string
  entityId: number | null
  success: boolean
  requestMethod: string
  requestPath: string
  correlationId: string | null
  createdAt: string
}

export interface BulkResult {
  requested: number
  processed: number
  message: string
}

export interface ImportResult {
  totalRows: number
  importedRows: number
  skippedRows: number
  errors: string[]
}
