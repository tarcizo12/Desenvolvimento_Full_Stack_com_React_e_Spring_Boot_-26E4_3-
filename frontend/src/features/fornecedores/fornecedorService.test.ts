import { incluirFornecedor, importarFornecedoresCsv, listarFornecedores } from './fornecedorService'

describe('Serviço de fornecedores', () => {
  afterEach(() => jest.restoreAllMocks())

  it('lista fornecedores a partir da API', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => [{ id: 1, nome: 'Fornecedor A', cnpj: '11.111.111/0001-11' }],
    } as Response)

    await expect(listarFornecedores()).resolves.toHaveLength(1)
  })

  it('envia cadastro de fornecedor', async () => {
    const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 201,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => ({
        id: 2,
        nome: 'Fornecedor B',
        cnpj: '22.222.222/0001-22',
      }),
    } as Response)

    await incluirFornecedor({
      nome: 'Fornecedor B',
      cnpj: '22.222.222/0001-22',
    })

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/fornecedores'),
      expect.objectContaining({ method: 'POST' }),
    )
  })

  it('envia arquivo CSV como multipart', async () => {
    const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      headers: new Headers({ 'content-type': 'text/plain' }),
      text: async () => 'Importação concluída',
    } as Response)

    await importarFornecedoresCsv(new File(['nome,cnpj'], 'fornecedores.csv', {
      type: 'text/csv',
    }))

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/fornecedores/importacao'),
      expect.objectContaining({ method: 'PUT', body: expect.any(FormData) }),
    )
  })
})
