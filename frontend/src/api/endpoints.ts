import { api } from './client'
import type {
  LeaderboardEntry,
  LeaderboardPeriod,
  NewsDto,
  PageDto,
  PlayerProfileDto,
  RunStartResponse,
  StatsDto,
  SubmitScoreResponse,
  TokenResponse,
} from './types'

/** Усі виклики власного REST API (ЛР3) в одному місці. */
export const gameApi = {
  register: (username: string, password: string, email?: string) =>
    api<TokenResponse>('/api/auth/register', {
      method: 'POST',
      body: { username, password, email: email || null },
      auth: false,
    }),

  login: (username: string, password: string) =>
    api<TokenResponse>('/api/auth/login', { method: 'POST', body: { username, password }, auth: false }),

  me: () => api<PlayerProfileDto>('/api/me'),

  updateBio: (bio: string) => api<PlayerProfileDto>('/api/me', { method: 'PATCH', body: { bio } }),

  player: (username: string) => api<PlayerProfileDto>(`/api/players/${encodeURIComponent(username)}`),

  leaderboard: (period: LeaderboardPeriod, page = 0, size = 20) =>
    api<PageDto<LeaderboardEntry>>(`/api/leaderboard?period=${period}&page=${page}&size=${size}`),

  stats: () => api<StatsDto>('/api/stats'),

  news: (page = 0, size = 3) => api<PageDto<NewsDto>>(`/api/news?page=${page}&size=${size}`),

  startRun: () => api<RunStartResponse>('/api/runs', { method: 'POST' }),

  submitScore: (runId: string, score: number, durationMs: number) =>
    api<SubmitScoreResponse>('/api/scores', { method: 'POST', body: { runId, score, durationMs } }),
}
