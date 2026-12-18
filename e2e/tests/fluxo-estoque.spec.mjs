import { expect, test } from '@playwright/test'
import { mkdir } from 'node:fs/promises'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const e2eDirectory = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const repositoryRoot = path.resolve(e2eDirectory, '..')
const evidenceDirectory = path.join(e2eDirectory, 'evidence')
const suppliersCsv = path.join(repositoryRoot, 'fornecedores.csv')
const suffix = Date.now().toString()
const categoryName = `E2E Categoria ${suffix}`
const initialProductName = `E2E Produto ${suffix}`
const updatedProductName = `E2E Produto Atualizado ${suffix}`

test.describe('Fluxo funcional local do Gerenciador de Estoque', () => {
  test('autentica, protege, importa, executa CRUD e exporta', async ({ page }) => {
    await mkdir(evidenceDirectory, { recursive: true })

    await page.goto('/login')
    await expect(page.getByRole('heading', { name: 'Acesso ao sistema' })).toBeVisible()
    await page.screenshot({ path: path.join(evidenceDirectory, '01-login.png') })

    await page.getByLabel('Usuário').fill('admin')
    await page.getByLabel('Senha').fill('admin123')
    await page.getByRole('button', { name: 'Entrar' }).click()
    await expect(page.getByRole('heading', { name: 'Produtos' })).toBeVisible()
    await expect(page.getByText('admin · ADMIN')).toBeVisible()

    await page.getByRole('link', { name: 'Categorias' }).click()
    await page.getByRole('link', { name: 'Nova categoria' }).click()
    await page.getByLabel('Nome', { exact: true }).fill(categoryName)
    await page.getByLabel('Descrição').fill('Categoria criada pela validação E2E.')
    await page.getByRole('button', { name: 'Salvar categoria' }).click()
    await expect(page.getByRole('cell', { name: categoryName })).toBeVisible()
    await page.screenshot({ path: path.join(evidenceDirectory, '02-categorias.png') })

    await page.getByRole('link', { name: 'Fornecedores' }).click()
    await page.getByLabel('Selecionar arquivo CSV de fornecedores')
      .setInputFiles(suppliersCsv)
    await page.getByRole('button', { name: 'Enviar CSV' }).click()
    await expect(page.getByText(/Importação concluída: 50 fornecedor\(es\) inserido\(s\)/))
      .toBeVisible()
    await expect(page.getByRole('table', { name: 'Fornecedores cadastrados' })).toBeVisible()
    await page.screenshot({ path: path.join(evidenceDirectory, '03-fornecedores.png') })

    await page.getByRole('link', { name: 'Produtos' }).click()
    await page.getByRole('link', { name: 'Novo produto' }).click()
    await page.getByLabel('Nome', { exact: true }).fill(initialProductName)
    await page.getByLabel('Descrição').fill('Produto de teste automatizado.')
    await page.getByLabel('Preço (R$)').fill('19.90')
    await page.getByLabel('Quantidade em estoque').fill('8')
    await page.getByLabel('Categoria').selectOption({ label: categoryName })
    await page.getByLabel('Fornecedor').selectOption({ index: 1 })
    await page.getByLabel('Data de validade').fill('2099-12-31')
    await page.getByLabel('Lote').fill(`LOTE-${suffix}`)
    await page.getByRole('button', { name: 'Salvar produto' }).click()

    const initialProductRow = page.getByRole('row').filter({ hasText: initialProductName })
    await expect(initialProductRow).toBeVisible()
    await initialProductRow.getByRole('link', { name: 'Editar' }).click()
    await page.getByLabel('Nome', { exact: true }).fill(updatedProductName)
    await page.getByLabel('Preço (R$)').fill('24.90')
    await page.getByRole('button', { name: 'Salvar produto' }).click()

    const updatedProductRow = page.getByRole('row').filter({ hasText: updatedProductName })
    await expect(updatedProductRow).toBeVisible()
    await page.screenshot({ path: path.join(evidenceDirectory, '04-produtos-crud.png') })

    const downloadPromise = page.waitForEvent('download')
    await page.getByRole('button', { name: 'Exportar CSV' }).click()
    const download = await downloadPromise
    expect(download.suggestedFilename()).toBe('produtos.csv')

    page.once('dialog', (dialog) => dialog.accept())
    await updatedProductRow.getByRole('button', { name: 'Excluir' }).click()
    await expect(page.getByRole('row').filter({ hasText: updatedProductName })).toHaveCount(0)

    await page.getByRole('button', { name: 'Sair' }).click()
    await expect(page.getByRole('heading', { name: 'Acesso ao sistema' })).toBeVisible()
    await page.getByLabel('Usuário').fill('user')
    await page.getByLabel('Senha').fill('user123')
    await page.getByRole('button', { name: 'Entrar' }).click()
    await expect(page.getByText('user · USER')).toBeVisible()
    await expect(page.getByRole('heading', { name: 'Produtos' })).toBeVisible()
    await expect(page.getByRole('link', { name: 'Novo produto' })).toHaveCount(0)
    await expect(page.getByRole('button', { name: 'Exportar CSV' })).toHaveCount(0)
    await page.screenshot({ path: path.join(evidenceDirectory, '05-acesso-consulta.png') })

    await page.getByRole('button', { name: 'Sair' }).click()
    await expect(page.getByRole('heading', { name: 'Acesso ao sistema' })).toBeVisible()
  })
})
