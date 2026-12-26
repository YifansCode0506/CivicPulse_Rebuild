export type AuthenticatedUser = {
  id: number
  email: string
  role: 'USER' | 'ADMIN'
}

export type CommunityEvent = {
  id: number
  title: string
  location: string
}