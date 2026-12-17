import { listarProdutos, incluirProduto, excluirProduto } from './produtoService'
import type { ProdutoInput } from './types'

describe('Servico de produtos', () => {
  afterEach(() => jest.restoreAllMocks())

  it('lista produtos convertendo o tipo da API', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => [{
        idProduto: 1,
        nome: 'Notebook',
        preco: 2500,
        quantidadeEstoque: 5,
        idCategoria: 1,
        idFornecedor: 1,
        perecivel: false,
        garantiaMeses: 12,
      }],
    } as Response)

    const produtos = await listarProdutos()

    expect(produtos[0]).toMatchObject({
      id: 1,
      nome: 'Notebook',
      tipoProduto: 'NAO_PERECIVEL',
      garantiaMeses: 12,
    })
  })

  it('envia cadastro com contrato esperado pela API', async () => {
    const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 201,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => ({
        idProduto: 2,
        nome: 'Leite',
        preco: 8,
        quantidadeEstoque: 3,
        idCategoria: 1,
        idFornecedor: 1,
        perecivel: true,
        dataValidade: '2027-01-01',
        lote: 'L1',
      }),
    } as Response)
    const dados: ProdutoInput = {
      tipoProduto: 'PERECIVEL',
      nome: 'Leite',
      preco: 8,
      quantidadeEstoque: 3,
      categoriaId: 1,
      fornecedorId: 1,
      dataValidade: '2027-01-01',
      lote: 'L1',
    }

    await expect(incluirProduto(dados)).resolves.toMatchObject({
      id: 2,
      tipoProduto: 'PERECIVEL',
    })
    expect(fetchMock.mock.calls[0][1]?.body).toContain('"perecivel":true')
  })

  it('chama DELETE na exclusao', async () => {
    const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 204,
      headers: new Headers(),
    } as Response)

    await excluirProduto(7)

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/produtos/7'),
      expect.objectContaining({ method: 'DELETE' }),
    )
  })
})
