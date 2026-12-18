import { spawnSync } from 'node:child_process'
import { mkdir, rm } from 'node:fs/promises'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { stopApplication } from './global-teardown.mjs'

const e2eDirectory = path.dirname(fileURLToPath(import.meta.url))
const repositoryRoot = path.resolve(e2eDirectory, '..')
const evidenceDirectory = path.join(e2eDirectory, 'evidence')
const projectName = 'inventory-e2e'
const backendCompose = [
  'compose',
  '-p', projectName,
  '-f', 'backend/docker-compose.yml',
  '-f', 'e2e/docker-compose.backend.yml',
]
const frontendCompose = [
  'compose',
  '-p', projectName,
  '-f', 'frontend/docker-compose.yml',
  '-f', 'e2e/docker-compose.frontend.yml',
]

const runDocker = (args, { capture = false, env = process.env } = {}) => {
  const result = spawnSync('docker', args, {
    cwd: repositoryRoot,
    encoding: 'utf8',
    env,
    stdio: capture ? ['ignore', 'pipe', 'pipe'] : 'inherit',
  })

  if (result.error) {
    throw new Error(`Não foi possível executar Docker: ${result.error.message}`)
  }
  if (result.status !== 0) {
    const details = capture ? result.stderr.trim() : ''
    throw new Error(`Docker Compose falhou (${result.status}). ${details}`)
  }
  return capture ? result.stdout.trim() : ''
}

const waitForUrl = async (url, label) => {
  const deadline = Date.now() + 240_000
  let lastError

  while (Date.now() < deadline) {
    try {
      const response = await fetch(url)
      if (response.ok) return
      lastError = new Error(`${label} respondeu HTTP ${response.status}`)
    } catch (error) {
      lastError = error
    }
    await new Promise((resolve) => setTimeout(resolve, 2_000))
  }

  throw new Error(`${label} não iniciou em até quatro minutos: ${lastError}`)
}

export default async function globalSetup() {
  try {
    await rm(evidenceDirectory, { recursive: true, force: true })
    await mkdir(evidenceDirectory, { recursive: true })
    await stopApplication()

    console.log('\n[E2E] Iniciando MySQL e API em um ambiente isolado...')
    runDocker([...backendCompose, 'build', '--no-cache', 'api'])
    runDocker([...backendCompose, 'up', '--detach', 'api'])

    console.log('[E2E] Aguardando a API...')
    await waitForUrl('http://localhost:8080/actuator/health', 'API')

    console.log('[E2E] Iniciando o frontend...')
    runDocker([...frontendCompose, 'build', '--no-cache', 'frontend'], {
      env: { ...process.env, COMPOSE_IGNORE_ORPHANS: 'true' },
    })
    runDocker([...frontendCompose, 'up', '--detach', 'frontend'], {
      env: { ...process.env, COMPOSE_IGNORE_ORPHANS: 'true' },
    })

    console.log('[E2E] Aguardando o frontend...')
    await waitForUrl('http://localhost:8082', 'Frontend')
  } catch (error) {
    try {
      await stopApplication()
    } catch (cleanupError) {
      console.error('[E2E] Também houve falha ao limpar os recursos parciais.', cleanupError)
    }
    throw error
  }
}
