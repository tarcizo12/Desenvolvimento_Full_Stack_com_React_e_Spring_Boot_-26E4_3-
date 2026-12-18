@echo off
setlocal

set "E2E_DIR=%~dp0..\..\e2e"

where node >nul 2>&1
if errorlevel 1 (
    echo [ERRO] Node.js 20 ou superior nao foi encontrado no PATH.
    exit /b 1
)

where npm >nul 2>&1
if errorlevel 1 (
    echo [ERRO] npm nao foi encontrado no PATH.
    exit /b 1
)

where npx >nul 2>&1
if errorlevel 1 (
    echo [ERRO] npx nao foi encontrado no PATH.
    exit /b 1
)

where docker >nul 2>&1
if errorlevel 1 (
    echo [ERRO] Docker nao foi encontrado no PATH.
    exit /b 1
)

node -e "process.exit(Number(process.versions.node.split('.')[0]) >= 20 ? 0 : 1)"
if errorlevel 1 (
    echo [ERRO] Instale Node.js 20 ou superior.
    exit /b 1
)

docker compose version >nul 2>&1
if errorlevel 1 (
    echo [ERRO] Docker Compose nao esta disponivel.
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo [ERRO] Inicie o Docker Desktop e tente novamente.
    exit /b 1
)

pushd "%E2E_DIR%"
if errorlevel 1 (
    echo [ERRO] Nao foi possivel acessar a pasta e2e.
    exit /b 1
)

if not exist "node_modules\@playwright\test\package.json" goto :instalar_dependencias
goto :instalar_navegador

:instalar_dependencias
echo Instalando as dependencias da automacao E2E...
call npm ci
if errorlevel 1 goto :falha

:instalar_navegador
echo Verificando/instalando o Chromium do Playwright...
call npx playwright install chromium
if errorlevel 1 goto :falha

echo Executando os testes E2E...
call npm run test:e2e
set "RESULTADO=%ERRORLEVEL%"
popd
exit /b %RESULTADO%

:falha
set "RESULTADO=%ERRORLEVEL%"
popd
echo [ERRO] A automacao E2E nao foi concluida. Consulte a mensagem acima.
exit /b %RESULTADO%
