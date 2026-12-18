# Gerenciador de Estoque - Full Stack

## 1. Visão geral

Este projeto é uma aplicação full stack para gerenciamento de produtos, categorias e fornecedores. Ele integra:

- **Backend:** Java 21, Spring Boot 3.3, Spring Data JPA, Spring Security, JWT, SpringDoc OpenAPI e MySQL.
- **Frontend:** React 18, TypeScript, Redux Toolkit, React Query, React Router e MUI.
- **Infraestrutura:** Docker, Docker Compose e Nginx.
- **Testes:** JUnit 5, Mockito, MockMvc, banco H2 e Jest/React Scripts.

O sistema permite autenticação real, autorização por perfis, CRUD de estoque, importação CSV e consulta de endereço por CEP. Os principais desafios foram integrar herança de produtos perecíveis e não perecíveis, preservar o CRUD em todas as camadas, proteger os recursos com JWT e manter comportamento equivalente no desenvolvimento local e nos containers.

### CSV de fornecedores para validação

O arquivo [`fornecedores.csv`](fornecedores.csv), na raiz do repositório, é uma amostra para quem for validar a aplicação. Ele contém 50 fornecedores sintéticos com CNPJs únicos, no formato aceito pela importação. Após iniciar o frontend e entrar com o usuário `admin`, acesse **Fornecedores**, selecione esse arquivo em **Importar CSV** e confirme em **Enviar CSV**. Registros cujo CNPJ já exista são ignorados; a amostra não contém dados reais.

## Evidências visuais e mockups

As imagens da interface e do modelo de dados estão organizadas em `docs/images/`:

- [Tela inicial](docs/images/Tela_Inicial.png)
- [Tela de produtos](docs/images/Tela%20Produtos.png)
- [Formulário de inclusão](docs/images/Formulario_Inclusao_Produto.png)
- [Tela de categorias](docs/images/Tela_Categorias.png)
- [Tela de fornecedores](docs/images/Tela_Fornecedores.png)
- [Diagrama de entidades](docs/images/diagrama-entidades.png)

Essas telas funcionam como mockups implementados e evidenciam a identidade visual, responsividade, navegação entre módulos e formulários utilizados pelo projeto.

## 2. Executar localmente

### Pré-requisitos

- Java 21.
- Node.js 22 e npm.
- Docker Desktop no Windows ou Docker Engine no Linux.
- Docker Compose.
- Git.

### Windows com scripts

Na raiz do projeto:

```bat
scripts\iniciar-tudo.bat
```

Para iniciar componentes separadamente:

```bat
scripts\windows\iniciar-backend.bat
scripts\windows\iniciar-frontend.bat
```

Para parar:

```bat
scripts\windows\parar-aplicacao.bat
```

### Linux ou macOS com scripts

Na raiz do projeto:

```bash
bash scripts/iniciar-tudo.sh
```

Para componentes separados:

```bash
bash scripts/linux/iniciar-backend.sh
bash scripts/linux/iniciar-frontend.sh
```

Para parar:

```bash
bash scripts/linux/parar-aplicacao.sh
```

### Execução manual do backend

Iniciar os bancos de desenvolvimento:

```bash
cd backend
docker compose up -d mysql-dev mysql-prod
```

Executar a API em Java:

```bash
cd backend/api
./mvnw spring-boot:run
```

No Windows:

```bat
cd backend\api
mvnw.cmd spring-boot:run
```

O perfil `dev` é ativado por padrão e espera o MySQL disponível em `localhost:3306`. Nos dois sistemas, a aplicação pode ser iniciada diretamente pelo Maven Wrapper, sem scripts auxiliares.

A API fica disponível em `http://localhost:8080`. A documentação Swagger fica em `http://localhost:8080/swagger-ui.html`.

### Execução manual do frontend

```bash
cd frontend
npm ci
npm start
```

O frontend fica disponível em `http://localhost:3000`.

## 3. Variáveis de ambiente

Backend:

| Variável | Padrão | Finalidade |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | Perfil Spring |
| `DB_URL` | Banco local na porta 3306 | URL JDBC |
| `DB_USERNAME` | `estoque_dev` | Usuário do banco |
| `DB_PASSWORD` | `estoque_dev` | Senha do banco |
| `JWT_SECRET` | Chave somente de desenvolvimento | Assinatura dos tokens |
| `JWT_EXPIRATION_MINUTES` | `30` | Validade do JWT |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:8082` | Origem permitida |
| `AUTH_ADMIN_USERNAME` | `admin` | Usuário administrador inicial |
| `AUTH_ADMIN_PASSWORD` | `admin123` | Senha inicial do administrador |
| `AUTH_USER_USERNAME` | `user` | Usuário comum inicial |
| `AUTH_USER_PASSWORD` | `user123` | Senha inicial do usuário comum |

Frontend:

| Variável | Padrão | Finalidade |
|---|---|---|
| `REACT_APP_API_BASE_URL` | `http://localhost:8080/com/api` | Base da API REST |

Para uso fora do ambiente local, todas as credenciais e o `JWT_SECRET` devem ser fornecidos externamente e substituídos pelos valores padrão.

## 4. Aplicação em Docker

Com Docker Desktop/Engine ativo:

```bash
cd backend
docker compose up --build -d

cd ../frontend
docker compose up --build -d
```

URLs locais:

- Frontend: `http://localhost:8082`
- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`

Os scripts fornecidos já executam build, inicialização e verificação de disponibilidade.

## 5. Perfis e credenciais

- `ADMIN`: consulta e pode criar, editar e excluir registros.
- `USER`: pode consultar registros, mas não pode alterar dados.

As credenciais locais iniciais são:

- `admin / admin123`
- `user / user123`

Em outros ambientes, essas credenciais devem ser substituídas por valores próprios.

## Autenticação JWT e testes manuais

O aplicativo utiliza autenticação JWT com dois perfis:

- `ADMIN`: possui acesso completo ao catálogo, categorias, fornecedores e exportação CSV.
- `USER`: possui acesso somente de consulta.

O fluxo utilizado pela aplicação é:

1. O frontend envia `username` e `password` para `POST /auth/login`.
2. O backend valida a senha com BCrypt.
3. O backend gera um JWT com validade padrão de 30 minutos.
4. O frontend guarda o token e o perfil em `sessionStorage`, na chave `estoque-auth-session`.
5. O frontend envia o token em todas as requisições protegidas no cabeçalho `Authorization: Bearer <token>`.
6. O backend valida a assinatura, o tempo de validade e o perfil antes de autorizar a operação.
7. O logout revoga o identificador do token no backend e remove os dados da sessão no frontend.

### Login pelo navegador

Inicie a aplicação:

```bat
scripts\iniciar-tudo.bat
```

Depois acesse `http://localhost:8082/login`.

Use o administrador para testar todas as funcionalidades:

```text
Usuário: admin
Senha: admin123
```

Use o usuário comum para testar apenas consulta:

```text
Usuário: user
Senha: user123
```

### Testes manuais recomendados

Com o usuário `admin`:

1. Faça login.
2. Consulte produtos, categorias e fornecedores.
3. Na tela **Fornecedores**, importe o arquivo [`fornecedores.csv`](fornecedores.csv) da raiz do projeto e confirme que 50 fornecedores são inseridos na primeira importação.
4. Importe o mesmo arquivo novamente e confirme que os CNPJs duplicados são ignorados.
5. Cadastre ou edite um produto.
6. Exclua um registro.
7. Clique em **Exportar CSV** na tela de produtos.
8. Confirme que o navegador inicia o download de `produtos.csv`.
9. Clique em **Sair** e confirme o redirecionamento para o login.

Com o usuário `user`:

1. Faça login.
2. Confirme que a consulta de produtos, categorias e fornecedores funciona.
3. Confirme que os botões de cadastro, edição, exclusão e exportação não são exibidos.
4. Tente acessar diretamente uma URL de cadastro, como `/produtos/novo`; o sistema deve redirecionar para `/produtos`.

### Testes manuais pelo Swagger

1. Acesse `http://localhost:8080/swagger-ui.html`.
2. Execute `POST /auth/login` com um dos usuários disponíveis.
3. Copie o campo `accessToken` da resposta.
4. Clique em **Authorize** no Swagger.
5. Informe:

```text
Bearer <access-token>
```

6. Teste os endpoints protegidos:
   - Sem token, endpoints protegidos devem responder `401`.
   - Com `user`, operações `POST`, `PUT` e `DELETE` devem responder `403`.
   - Com `admin`, operações autorizadas devem responder conforme o resultado esperado.
   - `POST /auth/logout` revoga o token utilizado.
   - Após o logout, reutilizar o mesmo token em um endpoint protegido deve responder `401`.

## 6. Atendimento aos requisitos da disciplina

| Requisitos | Evidência no projeto |
|---|---|
| Ambiente Spring/React integrado | Spring Boot, React, Docker Compose, scripts Windows/Linux e configuração CORS |
| Validação robusta do serviço REST | Bean Validation, tratamento centralizado de erros e status HTTP específicos |
| Frontend responsivo | React/TypeScript com CSS responsivo, navegação protegida e feedback visual |
| Mockup e identidade visual | Telas implementadas em `docs/images/` e diagrama de entidades |
| CRUD de criação e consulta | Endpoints REST e telas de listagem/cadastro |
| CRUD de atualização e exclusão | Endpoints `PUT`/`DELETE`, confirmação no frontend e testes funcionais |
| Exportação segura em CSV | Exportação autenticada exclusiva para `ADMIN`, com JWT e `no-store` |
| Comunicação segura | HTTPS recomendado para ambiente externo, JWT, CORS restrito e BCrypt |
| Validação da segurança | Testes de 401, 403, login inválido, logout e exportação sem token |
| Refatoração e padrões | Serviços separados, componentes React, Redux, React Query e exceções centralizadas |
| APIs REST seguras | Spring Security, autorização por perfil e validação de entrada |
| Logout seguro | Invalidação do JTI no backend e remoção da sessão no frontend |
| Disponibilidade CRUD | Health check do backend, Docker, H2 para testes e tratamento de falhas |

## 7. Testes

### Backend

Os testes unitários cobrem autenticação, JWT, revogação, categorias, produtos e importação CSV. Os testes de integração usam H2 em memória e MockMvc, validando login, autorização, logout e operações REST.

Os testes JUnit utilizam `@TestMethodOrder(MethodOrderer.OrderAnnotation.class)` e `@Order` dentro de cada classe. A suíte Maven executa as classes em ordem alfabética e os cenários funcionais são ordenados para criar primeiro as dependências, executar o CRUD e finalizar com limpeza e logout.

Atualmente a execução validada contém **34 testes backend**, incluindo 22 cenários funcionais de integração com H2, exportação protegida e health check. No frontend, a execução validada contém **17 testes**, executados sequencialmente em uma única instância do Jest.

Cobertura funcional atual da API:

- Login válido e inválido.
- Usuário autenticado no endpoint `/auth/me`.
- Acesso sem JWT.
- Permissões de `USER` e `ADMIN`.
- Validação de categoria, fornecedor e produto.
- Cadastro e consulta de categorias.
- Cadastro, duplicidade e importação CSV de fornecedores.
- Criação, consulta, atualização e exclusão de produtos.
- Revogação do token pelo logout.

Há margem para ampliar os testes de integração com cenários de reposição de estoque, movimentações externas, expiração real do JWT, concorrência de importação CSV e atualização/exclusão completos de categorias e fornecedores. Esses testes podem ser adicionados sem alterar o padrão sequencial já configurado.

```bash
cd backend/api
./mvnw test
```

No Windows:

```bat
cd backend\api
mvnw.cmd test
```

O perfil `test` é ativado pelo teste de integração e utiliza `application-test.properties`.

### Frontend

Os testes cobrem slice de autenticação, cliente HTTP, autenticação e serviços de domínio.

```bash
cd frontend
npm test -- --watchAll=false
npm run build
```

### Automação E2E

O projeto `e2e/` usa Playwright para subir a aplicação completa com Docker Compose, validar os fluxos principais no navegador e salvar evidências em `e2e/evidence/`. Antes de cada execução, apaga as capturas antigas, remove containers/volume do projeto isolado `inventory-e2e` e as imagens próprias da API/frontend; depois reconstrói ambas sem cache. Ao final, remove esses recursos temporários novamente. Imagens-base compartilhadas e dados do ambiente de desenvolvimento são preservados.

Requisitos adicionais: Node.js 20 ou superior, npm, Docker Desktop ou Docker Engine ativo e conexão à internet na primeira instalação do navegador Chromium. Os scripts abaixo verificam as dependências e o Docker, instalam o que estiver faltando e executam a automação completa.

Windows, na raiz do repositório:

```bat
scripts\windows\validar-e2e.bat
```

Linux ou macOS, na raiz do repositório:

```bash
bash scripts/linux/validar-e2e.sh
```

O comando `npm run test:e2e` executa os testes E2E em sequência, captura evidências de login, categorias, fornecedores, produtos e acesso de consulta e encerra os containers/volume de teste. As capturas ficam em `e2e/evidence/`.

Também é possível executar manualmente, entrando em `e2e/`: `npm ci`, `npx playwright install chromium` e `npm run test:e2e`.

Se uma execução for interrompida à força e deixar recursos de teste ativos, finalize somente o ambiente E2E com `npm run e2e:stop` dentro da pasta `e2e`. Esse comando remove containers, volume e imagens próprias do projeto `inventory-e2e`; não o utilize para encerrar o ambiente normal de desenvolvimento.

O escopo desta documentação é a execução e validação da aplicação em `localhost`.

## 8. Qualidade e segurança

A aplicação utiliza validação de DTO, senhas BCrypt, JWT com expiração, autorização por perfil, revogação de token no logout, CORS restrito e mensagens genéricas para erros internos. Os testes registrados utilizam nomes em português, `@DisplayName` e logs de teste com prefixo `[TESTE]`.
