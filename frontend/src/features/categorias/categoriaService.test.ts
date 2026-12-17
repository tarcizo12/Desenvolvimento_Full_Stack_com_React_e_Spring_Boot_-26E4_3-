import { incluirCategoria, listarCategorias } from './categoriaService'

describe('Serviço de categorias', () => {
  afterEach(() => jest.restoreAllMocks())

  it('lista categorias a partir da API', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => [{ id: 1, nome: 'Eletrônicos', descricao: 'Produtos' }],
    } as Response)

    await expect(listarCategorias()).resolves.toEqual([
      { id: 1, nome: 'Eletrônicos', descricao: 'Produtos' },
    ])
  })

  it('envia os dados para criar uma categoria', async () => {
    const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 201,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => ({ id: 2, nome: 'Livros', descricao: null }),
    } as Response)

    await expect(incluirCategoria({
      nome: 'Livros',
      descricao: 'Itens impressos',
    })).resolves.toMatchObject({ id: 2, nome: 'Livros' })

    expect(fetchMock.mock.calls[0][1]?.body).toContain('"nome":"Livros"')
  })
})
