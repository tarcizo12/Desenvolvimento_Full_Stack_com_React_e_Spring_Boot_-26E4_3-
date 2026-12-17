import authReducer, { loggedIn, loggedOut } from './authSlice'

describe('Redux auth slice', () => {
  it('armazena uma sessão autenticada e limpa seus dados no logout', () => {
    const initialState = {
      accessToken: '',
      expiresIn: 0,
      displayName: '',
      role: '',
    }
    const loggedInState = authReducer(initialState, loggedIn({
      accessToken: 'jwt',
      expiresIn: 1800,
      username: 'Ada',
      role: 'ADMIN',
    }))

    expect(loggedInState.displayName).toBe('Ada')
    expect(loggedInState.accessToken).toBe('jwt')
    expect(authReducer(loggedInState, loggedOut()).displayName).toBe('')
  })
})
