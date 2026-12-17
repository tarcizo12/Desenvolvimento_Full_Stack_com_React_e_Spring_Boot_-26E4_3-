import { login } from './authService'

describe('Servico de autenticacao', () => {
  afterEach(() => jest.restoreAllMocks())

  it('autentica usuario e retorna os dados da sessao', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => ({
        accessToken: 'jwt',
        expiresIn: 1800,
        username: 'admin',
        role: 'ADMIN',
      }),
    } as Response)

    await expect(login('admin', 'admin123')).resolves.toEqual({
      accessToken: 'jwt',
      expiresIn: 1800,
      username: 'admin',
      role: 'ADMIN',
    })
  })
})
