import { spawnSync } from 'node:child_process'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const e2eDirectory = path.dirname(fileURLToPath(import.meta.url))
const repositoryRoot = path.resolve(e2eDirectory, '..')
const appImages = ['inventory-e2e-api:latest', 'inventory-e2e-frontend:latest']

const runCleanup = (args, { capture = false } = {}) => {
  const result = spawnSync('docker', args, {
    cwd: repositoryRoot,
    encoding: 'utf8',
    stdio: capture ? ['ignore', 'pipe', 'pipe'] : 'inherit',
  })
  if (result.error) {
    throw new Error(`[E2E] Falha ao executar limpeza do Docker: ${result.error.message}`)
  }
  if (result.status !== 0) {
    const details = capture ? result.stderr.trim() : ''
    throw new Error(
      `[E2E] Limpeza Docker terminou com código ${result.status}. ${details}`,
    )
  }
  return capture ? result.stdout.trim() : ''
}

export async function stopApplication() {
  console.log('\n[E2E] Removendo somente containers, volume e imagens do projeto inventory-e2e...')
  runCleanup([
    'compose', '-p', 'inventory-e2e',
    '-f', 'frontend/docker-compose.yml',
    '-f', 'e2e/docker-compose.frontend.yml',
    'rm', '--force', '--stop', 'frontend',
  ])
  runCleanup([
    'compose', '-p', 'inventory-e2e',
    '-f', 'backend/docker-compose.yml',
    '-f', 'e2e/docker-compose.backend.yml',
    'down', '--volumes', '--remove-orphans',
  ])

  for (const image of appImages) {
    const imageId = runCleanup(['image', 'ls', '--quiet', image], { capture: true })
    if (imageId) {
      runCleanup(['image', 'rm', image])
    }
  }
}

export default async function globalTeardown() {
  await stopApplication()
}
