import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { setUnauthorizedHandler } from '../api/client'
import { gameApi } from '../api/endpoints'
import type { PlayerDto, TokenResponse } from '../api/types'
import { storage } from '../lib/storage'
import { flushPendingScores } from '../lib/pendingScores'

interface AuthState {
  player: PlayerDto | null
  isLoggedIn: boolean
  login: (username: string, password: string) => Promise<void>
  register: (username: string, password: string, email?: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthState | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  // Токен і гравець відновлюються з localStorage - користувач лишається в системі після перезавантаження
  const [player, setPlayer] = useState<PlayerDto | null>(() => (storage.getToken() ? storage.getPlayer() : null))

  const applyToken = useCallback((response: TokenResponse) => {
    storage.setToken(response.token)
    storage.setPlayer(response.player)
    setPlayer(response.player)
  }, [])

  const logout = useCallback(() => {
    storage.setToken(null)
    storage.setPlayer(null)
    setPlayer(null)
  }, [])

  const login = useCallback(
    async (username: string, password: string) => applyToken(await gameApi.login(username, password)),
    [applyToken],
  )

  const register = useCallback(
    async (username: string, password: string, email?: string) =>
      applyToken(await gameApi.register(username, password, email)),
    [applyToken],
  )

  // Прострочений токен -> сервер відповідає 401 -> виходимо
  useEffect(() => {
    setUnauthorizedHandler(logout)
    return () => setUnauthorizedHandler(null)
  }, [logout])

  // Відправити результати, які не дійшли до сервера через відсутність мережі
  useEffect(() => {
    if (!player) return
    void flushPendingScores()
    const onOnline = () => void flushPendingScores()
    window.addEventListener('online', onOnline)
    return () => window.removeEventListener('online', onOnline)
  }, [player])

  const value = useMemo(
    () => ({ player, isLoggedIn: player !== null, login, register, logout }),
    [player, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthState {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return context
}
