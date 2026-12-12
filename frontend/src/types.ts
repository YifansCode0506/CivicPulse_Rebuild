export type AuthenticatedUser = {
  id: number
  email: string
  role: 'USER' | 'ADMIN'
}