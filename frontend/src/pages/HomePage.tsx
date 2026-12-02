import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { gameApi } from '../api/endpoints'
import type { LeaderboardEntry, NewsDto, StatsDto } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { SITE_URL } from '../config'
import { formatDate } from '../lib/format'

export function HomePage() {
  const { isLoggedIn } = useAuth()
  const [stats, setStats] = useState<StatsDto | null>(null)
  const [top, setTop] = useState<LeaderboardEntry[]>([])
  const [news, setNews] = useState<NewsDto[]>([])
  const [offline, setOffline] = useState(false)

  useEffect(() => {
    Promise.all([gameApi.stats(), gameApi.leaderboard('week', 0, 5), gameApi.news(0, 3)])
      .then(([s, t, n]) => {
        setStats(s)
        setTop(t.items)
        setNews(n.items)
      })
      .catch(() => setOffline(true))
  }, [])

  return (
    <>
      <section className="hero">
        <div className="container hero-content">
          <img src="/img/bird.png" alt="Пташка Flurpy" className="hero-bird" />
          <div>
            <h1>Махай крилами. Оминай труби. Стріляй ракетами.</h1>
            <p className="lead">Нескінченний політ, одна спроба. Скільки труб пролетиш ти?</p>
            <p className="hero-actions">
              <Link to="/play" className="btn btn-play btn-big">
                Грати
              </Link>
              {!isLoggedIn && (
                <Link to="/register" className="btn btn-ghost btn-big">
                  Створити акаунт
                </Link>
              )}
            </p>
          </div>
        </div>
      </section>

      <main className="container grid-3 lift">
        <section className="card stats-card">
          <h2>Статистика</h2>
          {offline && <p className="muted">Сервер зараз недоступний, але грати можна - рекорд збережеться локально.</p>}
          {stats && (
            <ul className="stat-list">
              <li>
                <span>{stats.players}</span> гравців
              </li>
              <li>
                <span>{stats.scores}</span> забігів
              </li>
              <li>
                <span>{stats.topScore ?? '-'}</span> найкращий рахунок
              </li>
            </ul>
          )}
        </section>

        <section className="card">
          <h2>Топ тижня</h2>
          {top.length === 0 && !offline && <p className="muted">Цього тижня ще ніхто не грав.</p>}
          <ol className="mini-board">
            {top.map((row) => (
              <li key={row.username}>
                <Link to={`/players/${row.username}`}>{row.username}</Link>
                <strong>{row.bestScore}</strong>
              </li>
            ))}
          </ol>
          <Link to="/leaderboard">Уся таблиця →</Link>
        </section>

        <section className="card">
          <h2>Новини</h2>
          {news.map((post) => (
            <article key={post.id} className="news-mini">
              <a href={`${SITE_URL}/news/${post.id}`}>{post.title}</a>
              <div className="muted small">
                {formatDate(post.publishedAt)} · коментарів: {post.comments}
              </div>
            </article>
          ))}
          <a href={`${SITE_URL}/news`}>Усі новини на сайті →</a>
        </section>
      </main>
    </>
  )
}
