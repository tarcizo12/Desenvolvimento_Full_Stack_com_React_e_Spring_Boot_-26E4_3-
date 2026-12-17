import { createSlice, type PayloadAction } from '@reduxjs/toolkit'

export const STORAGE_KEY = 'estoque-auth-session'

export interface AuthSession {
  accessToken: string
  expiresIn: number
  username: string
  role: string
}

interface AuthState {
  accessToken: string
  expiresIn: number
  displayName: string
  role: string
}

const stored = (() => {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as AuthSession) : null
  } catch {
    return null
  }
})()

const initialState: AuthState = {
  accessToken: stored?.accessToken ?? '',
  expiresIn: stored?.expiresIn ?? 0,
  displayName: stored?.username ?? '',
  role: stored?.role ?? '',
}

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    loggedIn: (state, action: PayloadAction<AuthSession>) => {
      state.accessToken = action.payload.accessToken
      state.expiresIn = action.payload.expiresIn
      state.displayName = action.payload.username.trim()
      state.role = action.payload.role
      sessionStorage.setItem(STORAGE_KEY, JSON.stringify(action.payload))
    },
    loggedOut: (state) => {
      state.accessToken = ''
      state.expiresIn = 0
      state.displayName = ''
      state.role = ''
      sessionStorage.removeItem(STORAGE_KEY)
    },
  },
})

export const { loggedIn, loggedOut } = authSlice.actions
export default authSlice.reducer
