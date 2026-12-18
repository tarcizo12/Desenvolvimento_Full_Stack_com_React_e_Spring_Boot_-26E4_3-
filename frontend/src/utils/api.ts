const API_BASE_URL = (
  process.env.REACT_APP_API_BASE_URL ?? 'http://localhost:8080/com/api'
).replace(/\/$/, '')

const API_ROOT_URL = API_BASE_URL.endsWith('/com/api')
  ? API_BASE_URL.slice(0, -'/com/api'.length)
  : API_BASE_URL

const REQUEST_TIMEOUT_MS = 15_000
const TOKEN_STORAGE_KEY = 'estoque-auth-session'

let unauthorizedHandler: (() => void) | undefined

export const setUnauthorizedHandler = (handler: (() => void) | undefined) => {
  unauthorizedHandler = handler
}

const getAccessToken = (): string | undefined => {
  try {
    const raw = sessionStorage.getItem(TOKEN_STORAGE_KEY)
    if (!raw) return undefined
    const session = JSON.parse(raw) as { accessToken?: string }
    return session.accessToken
  } catch {
    return undefined
  }
}

interface ApiErrorBody {
  mensagem?: string
}

export class ApiError extends Error {
  readonly status?: number

  constructor(
    message: string,
    status?: number,
  ) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

const request = async <T>(
  path: string,
  init: RequestInit = {},
  externalSignal?: AbortSignal,
): Promise<T> => {
  const baseUrl = path === '/auth' || path.startsWith('/auth/')
    ? API_ROOT_URL
    : API_BASE_URL
  const controller = new AbortController()
  const abortRequest = () => controller.abort(externalSignal?.reason)

  if (externalSignal?.aborted) {
    abortRequest()
  } else {
    externalSignal?.addEventListener('abort', abortRequest, { once: true })
  }

  let timeoutId: number | undefined
  const timeout = new Promise<never>((_, reject) => {
    timeoutId = window.setTimeout(() => {
      controller.abort()
      reject(new ApiError('A requisição excedeu o tempo limite.'))
    }, REQUEST_TIMEOUT_MS)
  })

  try {
    const response = await Promise.race([
      fetch(`${baseUrl}${path}`, {
        ...init,
        signal: controller.signal,
        headers: {
          ...init.headers,
          ...(getAccessToken()
            ? { Authorization: `Bearer ${getAccessToken()}` }
            : {}),
        },
      }),
      timeout,
    ])

    if (!response.ok) {
      if (response.status === 401 && !(path === '/auth' || path.startsWith('/auth/'))) {
        unauthorizedHandler?.()
      }
      let mensagem = `Erro na requisição (${response.status}).`
      try {
        const body = (await response.json()) as ApiErrorBody
        if (body.mensagem) mensagem = body.mensagem
      } catch {
        // A resposta pode não conter JSON; o status HTTP continua disponível.
      }
      throw new ApiError(mensagem, response.status)
    }

    if (response.status === 204) return undefined as T

    const contentType = response.headers.get('content-type') ?? ''
    if (contentType.includes('application/json')) {
      const body: unknown = await response.json()
      return body as T
    }
    const body: unknown = await response.text()
    return body as T
  } finally {
    if (timeoutId !== undefined) window.clearTimeout(timeoutId)
    externalSignal?.removeEventListener('abort', abortRequest)
  }
}

export const apiGet = <T>(path: string, signal?: AbortSignal): Promise<T> =>
  request<T>(path, {}, signal)

export const apiPost = <T>(
  path: string,
  body: unknown,
  signal?: AbortSignal,
): Promise<T> =>
  request<T>(
    path,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    },
    signal,
  )

export const apiPut = <T>(
  path: string,
  body: unknown,
  signal?: AbortSignal,
): Promise<T> =>
  request<T>(
    path,
    {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    },
    signal,
  )

export const apiDelete = (path: string, signal?: AbortSignal): Promise<void> =>
  request<void>(path, { method: 'DELETE' }, signal)

export const apiUpload = <T>(
  path: string,
  formData: FormData,
  signal?: AbortSignal,
): Promise<T> =>
  request<T>(path, { method: 'PUT', body: formData }, signal)

export const apiDownload = async (
  path: string,
  filename: string,
  signal?: AbortSignal,
): Promise<void> => {
  const controller = new AbortController()
  if (signal?.aborted) controller.abort(signal.reason)

  const baseUrl = path === '/auth' || path.startsWith('/auth/')
    ? API_ROOT_URL
    : API_BASE_URL
  const response = await fetch(`${baseUrl}${path}`, {
    method: 'GET',
    signal: signal ?? controller.signal,
    headers: getAccessToken()
      ? { Authorization: `Bearer ${getAccessToken()}` }
      : {},
  })

  if (!response.ok) {
    if (response.status === 401) unauthorizedHandler?.()
    throw new ApiError(
      `Não foi possível exportar os dados (${response.status}).`,
      response.status,
    )
  }

  const blob = await response.blob()
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.URL.revokeObjectURL(url)
}
