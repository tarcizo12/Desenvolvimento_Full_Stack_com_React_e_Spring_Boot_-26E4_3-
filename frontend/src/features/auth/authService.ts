import { ApiError, apiPost } from '../../utils/api'
import type { AuthSession } from '../../store/authSlice'

interface LoginApiResponse {
  accessToken: string
  expiresIn: number
  username: string
  role: string
}

export const login = async (
  username: string,
  password: string,
): Promise<AuthSession> => {
  const response = await apiPost<LoginApiResponse>('/auth/login', {
    username,
    password,
  })

  if (!response.accessToken) {
    throw new ApiError('A API não retornou um token de acesso.')
  }

  return response
}
