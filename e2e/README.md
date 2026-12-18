# Automação E2E local

Este projeto usa Playwright para iniciar e validar a aplicação inteira em containers locais. O banco é separado do ambiente de desenvolvimento e descartado ao final da execução.

## Requisitos

- Node.js e npm.
- Docker Desktop ou Docker Engine com Docker Compose ativo.
- Chromium do Playwright, instalado uma vez com `npx playwright install chromium`.

## Executar

Na raiz do repositório, use o script correspondente ao sistema:

Windows:

```bat
scripts\windows\validar-e2e.bat
```

Linux/macOS:

```bash
bash scripts/linux/validar-e2e.sh
```

Os lançadores verificam Node.js 20+, npm e Docker ativo; instalam as dependências E2E se estiverem ausentes, garantem o Chromium do Playwright e executam os testes.

Execução manual, a partir desta pasta:

```bash
npm ci
npx playwright install chromium
npm run test:e2e
```

`npm run test:e2e` inicia a aplicação isolada, executa o fluxo no navegador e salva as capturas em `evidence/`.

Os testes são sequenciais e cobrem autenticação ADMIN/USER, criação e consulta de categoria, importação do CSV da raiz, CRUD de produto, exportação CSV e logout. No início de cada execução, todo o conteúdo anterior de `evidence/` é removido; as capturas novas ficam nessa pasta.

## Isolamento e recuperação

A aplicação de teste usa o projeto Docker `inventory-e2e`, containers com sufixo `e2e` e um volume MySQL descartável próprio. Antes de cada execução, os containers e o volume desse projeto são removidos, e as imagens próprias da API e do frontend são apagadas. As imagens são reconstruídas sem cache para validar a compilação desde o início. Ao final, containers, volume e imagens E2E são removidos novamente. Imagens-base compartilhadas (por exemplo, MySQL, Maven, Node e Nginx) são preservadas; nenhum recurso de outros projetos Docker é limpo.

Se a execução for interrompida à força, execute `npm run e2e:stop` para encerrar e remover somente containers, volume e imagens próprias desse ambiente de teste.
