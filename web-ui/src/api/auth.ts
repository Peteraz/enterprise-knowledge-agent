import { http, type ApiResult } from './http'

export interface LoginRequest {
  username: string
  password: string
}

export interface TokenResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
}

export interface UserProfile {
  userId: number
  username: string
  displayName: string
  roleCodes: string[]
  permissionCodes: string[]
}

export async function loginApi(payload: LoginRequest) {
  const response = await http.post<ApiResult<TokenResponse>>('/auth/login', payload)
  return response.data
}

export async function getProfileApi() {
  const response = await http.get<ApiResult<UserProfile>>('/auth/me')
  return response.data
}
