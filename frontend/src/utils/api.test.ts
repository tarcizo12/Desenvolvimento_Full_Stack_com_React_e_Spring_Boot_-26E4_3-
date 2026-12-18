import { ApiError, apiGet, apiPost, setUnauthorizedHandler } from './api'

describe('Cliente HTTP centralizado', () => {
  afterEach(() => {
    jest.restoreAllMocks()
    sessionStorage.clear()
  })

  it('realiza GET e interpreta JSON', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => [{ id: 1 }],
    } as Response)

    await expect(apiGet<Array<{ id: number }>>('/categorias'))
      .resolves.toEqual([{ id: 1 }])
  })

  it('envia Authorization quando existe uma sessao', async () => {
    sessionStorage.setItem('estoque-auth-session', JSON.stringify({
      accessToken: 'jwt-de-teste',
    }))
    const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 204,
      headers: new Headers(),
    } as Response)

    await apiPost<void>('/auth/logout', {})

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/auth/logout'),
      expect.objectContaining({
        headers: expect.objectContaining({
          Authorization: 'Bearer jwt-de-teste',
        }),
      }),
    )
  })

  it('converte resposta HTTP de erro em ApiError', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 400,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => ({ mensagem: 'Dados invalidos' }),
    } as Response)

    await expect(apiGet('/produtos')).rejects.toMatchObject({
      message: 'Dados invalidos',
      status: 400,
    })
  })

  it('executa handler global para resposta nao autorizada', async () => {
    const handler = jest.fn()
    setUnauthorizedHandler(handler)
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
      headers: new Headers(),
      json: async () => ({}),
    } as Response)

    await expect(apiGet('/produtos')).rejects.toBeInstanceOf(ApiError)
    expect(handler).toHaveBeenCalled()
    setUnauthorizedHandler(undefined)
  })

  it('nao redireciona quando o login retorna credenciais invalidas', async () => {
    const handler = jest.fn()
    setUnauthorizedHandler(handler)
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => ({ mensagem: 'Usuário ou senha inválidos' }),
    } as Response)

    await expect(apiPost('/auth/login', {
      username: 'admin',
      password: 'incorreta',
    })).rejects.toMatchObject({
      status: 401,
      message: 'Usuário ou senha inválidos',
    })
    expect(handler).not.toHaveBeenCalled()
    setUnauthorizedHandler(undefined)
  })
})
