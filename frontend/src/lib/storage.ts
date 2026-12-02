import type { PlayerDto } from '../api/types'

/**
 * Локальне збереження на пристрої користувача (localStorage) - одна з вимог ЛР2.
 * Усі звернення обгорнуті в try/catch: у приватному режимі браузера localStorage може бути недоступний.
 */

const KEYS = {
  token: 'flurpy.token',
  player: 'flurpy.player',
  settings: 'flurpy.settings',
  history: 'flurpy.history',
  pending: 'flurpy.pendingScores',
  localBest: 'flurpy.localBest',
  weather: 'flurpy.weatherCache',
} as const

function read<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key)
    return raw === null ? fallback : (JSON.parse(raw) as T)
  } catch {
    return fallback
  }
}

function write(key: string, value: unknown) {
  try {
    if (value === null || value === undefined) {
      localStorage.removeItem(key)
    } else {
      localStorage.setItem(key, JSON.stringify(value))
    }
  } catch {
    // сховище заповнене або вимкнене - працюємо без нього
  }
}

// ---------- Типи збережених даних ----------

export interface Settings {
  /** Автоматично відправляти результат на сервер */
  autoSubmit: boolean
}

export const DEFAULT_SETTINGS: Settings = {
  autoSubmit: true,
}

export interface RunRecord {
  score: number
  durationMs: number
  playedAt: string
  /** saved - на сервері, pending - чекає мережі, local - без акаунта, rejected - відхилено сервером */
  status: 'saved' | 'pending' | 'local' | 'rejected'
}

export interface PendingScore {
  runId: string
  score: number
  durationMs: number
  playedAt: string
}

export interface WeatherCache {
  fetchedAt: number
  data: unknown
}

const HISTORY_LIMIT = 20

export const storage = {
  getToken: () => read<string | null>(KEYS.token, null),
  setToken: (token: string | null) => write(KEYS.token, token),

  getPlayer: () => read<PlayerDto | null>(KEYS.player, null),
  setPlayer: (player: PlayerDto | null) => write(KEYS.player, player),

  getSettings: (): Settings => ({ ...DEFAULT_SETTINGS, ...read<Partial<Settings>>(KEYS.settings, {}) }),
  setSettings: (settings: Settings) => write(KEYS.settings, settings),

  getHistory: () => read<RunRecord[]>(KEYS.history, []),
  addToHistory(run: RunRecord) {
    write(KEYS.history, [run, ...this.getHistory()].slice(0, HISTORY_LIMIT))
  },
  updateLatestStatus(status: RunRecord['status']) {
    const [latest, ...rest] = this.getHistory()
    if (latest) {
      write(KEYS.history, [{ ...latest, status }, ...rest])
    }
  },
  clearHistory: () => write(KEYS.history, null),

  getLocalBest: () => read<number>(KEYS.localBest, 0),
  setLocalBest: (score: number) => write(KEYS.localBest, score),

  getPending: () => read<PendingScore[]>(KEYS.pending, []),
  setPending: (items: PendingScore[]) => write(KEYS.pending, items.length ? items : null),

  getWeatherCache: () => read<WeatherCache | null>(KEYS.weather, null),
  setWeatherCache: (cache: WeatherCache) => write(KEYS.weather, cache),

}
