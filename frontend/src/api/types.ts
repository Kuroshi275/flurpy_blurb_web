// Типи відповідей REST API (відповідають ApiDtos.java на бекенді)

export interface PlayerDto {
  username: string
  role: 'USER' | 'ADMIN'
  bio: string | null
  createdAt: string
}

export interface TokenResponse {
  token: string
  tokenType: string
  expiresIn: number
  player: PlayerDto
}

export interface ScoreDto {
  id: number
  username: string
  score: number
  durationMs: number
  createdAt: string
}

export interface PlayerProfileDto {
  player: PlayerDto
  bestScore: number
  games: number
  rank: number
  recent: ScoreDto[]
}

export interface LeaderboardEntry {
  rank: number
  username: string
  bestScore: number
  games: number
}

export interface PageDto<T> {
  items: T[]
  page: number
  size: number
  totalItems: number
  totalPages: number
}

export interface RunStartResponse {
  runId: string
  startedAt: string
}

export interface SubmitScoreResponse {
  scoreId: number
  score: number
  personalBest: number
  newPersonalBest: boolean
  rank: number
}

export interface NewsDto {
  id: number
  title: string
  body: string
  author: string | null
  publishedAt: string
  comments: number
}

export interface StatsDto {
  players: number
  scores: number
  topScore: number | null
}

export type LeaderboardPeriod = 'day' | 'week' | 'all'
