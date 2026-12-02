import { API_URL } from '../config'
import { storage } from '../lib/storage'

/** Помилка API з кодом статусу і повідомленням сервера (поле detail з Problem Details). */
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }

  /** true, якщо сервер недоступний (немає мережі), а не відповів помилкою. */
  get isNetworkError(): boolean {
    return this.status === 0
  }
}

/** Викликається при 401 - AuthContext підписується, щоб розлогінити користувача. */
let onUnauthorized: (() => void) | null = null
export function setUnauthorizedHandler(handler: (() => void) | null) {
  onUnauthorized = handler
}

const STATUS_MESSAGES: Record<number, string> = {
  400: 'Некоректні дані',
  401: 'Потрібно увійти',
  403: 'Недостатньо прав',
  404: 'Не знайдено',
  409: 'Конфлікт даних',
  422: 'Сервер відхилив результат',
  500: 'Помилка сервера',
}

export async function api<T>(path: string, options: { method?: string; body?: unknown; auth?: boolean } = {}): Promise<T> {
  const headers: Record<string, string> = {}
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  const token = storage.getToken()
  if (token && options.auth !== false) {
    headers['Authorization'] = `Bearer ${token}`
  }

  let response: Response
  try {
    response = await fetch(`${API_URL}${path}`, {
      method: options.method ?? 'GET',
      headers,
      body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
    })
  } catch {
    throw new ApiError(0, 'Сервер недоступний. Перевір підключення до інтернету.')
  }

  if (response.status === 401 && token && options.auth !== false) {
    onUnauthorized?.()
  }

  if (!response.ok) {
    let message = STATUS_MESSAGES[response.status] ?? `Помилка ${response.status}`
    try {
      const problem = await response.json()
      if (typeof problem?.detail === 'string' && problem.detail) {
        message = problem.detail
      }
    } catch {
      // тіло відповіді не JSON - лишаємо стандартне повідомлення
    }
    throw new ApiError(response.status, message)
  }

  if (response.status === 204) {
    return undefined as T
  }
  return (await response.json()) as T
}
