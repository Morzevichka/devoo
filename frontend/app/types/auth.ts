export type LoginRequest = {
  username: string
  password: string
}

export type RegisterRequest = {
  email: string
  login: string
  first_name: string
  last_name: string
  password: string
}

export type AuthUser = {
  id: string
  email: string
  login: string
  first_name: string
  last_name: string
  role: 'USER' | 'ADMIN'
}
