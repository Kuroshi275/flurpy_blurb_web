import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { gameApi } from '../api/endpoints'
import type { LeaderboardEntry, LeaderboardPeriod, PageDto } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { LeaderboardTable } from '../components/LeaderboardTable'

const PERIODS: { value: LeaderboardPeriod; title: string }[] = [
  { value: 'day', title: 'За добу' },
  { value: 'week', title: 'За тиждень' },
  { value: 'all', title: 'За весь час' },
]

export function LeaderboardPage() {
  const { player } = useAuth()
  const [params, setParams] = useSearchParams()
  const period = (PERIODS.find((p) => p.value === params.get('period'))?.value ?? 'all') as LeaderboardPeriod
  const page = Math.max(0, Number(params.get('page') ?? 0) || 0)

  const [data, setData] = useState<PageDto<LeaderboardEntry> | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    gameApi
      .leaderboard(period, page, 20)
      .then((d) => !cancelled && setData(d))
      .catch((e: Error) => !cancelled && setError(e.message))
      .finally(() => !cancelled && setLoading(false))
    return () => {
      cancelled = true
    }
  }, [period, page])

  const go = (next: { period?: LeaderboardPeriod; page?: number }) =>
    setParams({ period: next.period ?? period, page: String(next.page ?? 0) })

  return (
    <main className="container">
      <section className="card">
        <h1>Таблиця рекордів</h1>
        <nav className="tabs">
          {PERIODS.map((p) => (
            <button key={p.value} className={p.value === period ? 'active' : ''} onClick={() => go({ period: p.value })}>
              {p.title}
            </button>
          ))}
        </nav>

        {loading && <p className="muted">Завантаження...</p>}
        {error && <p className="alert error">{error}</p>}
        {data && !loading && data.items.length === 0 && <p className="muted">За цей період рекордів немає.</p>}
        {data && !loading && data.items.length > 0 && <LeaderboardTable rows={data.items} highlight={player?.username} />}

        {data && data.totalPages > 1 && (
          <div className="pager">
            <button disabled={page === 0} onClick={() => go({ page: page - 1 })}>
              ← Назад
            </button>
            <span>
              Сторінка {page + 1} з {data.totalPages}
            </span>
            <button disabled={page + 1 >= data.totalPages} onClick={() => go({ page: page + 1 })}>
              Далі →
            </button>
          </div>
        )}
      </section>
    </main>
  )
}
