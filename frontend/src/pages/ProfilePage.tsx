import { useEffect, useState, type FormEvent } from 'react'
import { useParams } from 'react-router-dom'
import { gameApi } from '../api/endpoints'
import type { PlayerProfileDto } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { formatDate, formatDateTime, formatDuration } from '../lib/format'

export function ProfilePage() {
  const { username = '' } = useParams()
  const { player: me } = useAuth()
  const isMe = me?.username.toLowerCase() === username.toLowerCase()

  const [profile, setProfile] = useState<PlayerProfileDto | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [editing, setEditing] = useState(false)
  const [bio, setBio] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    let cancelled = false
    setProfile(null)
    setError(null)
    gameApi
      .player(username)
      .then((p) => {
        if (cancelled) return
        setProfile(p)
        setBio(p.player.bio ?? '')
      })
      .catch((e: Error) => !cancelled && setError(e.message))
    return () => {
      cancelled = true
    }
  }, [username])

  const save = async (event: FormEvent) => {
    event.preventDefault()
    setSaving(true)
    try {
      setProfile(await gameApi.updateBio(bio))
      setEditing(false)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Помилка')
    } finally {
      setSaving(false)
    }
  }

  if (error) return <main className="container narrow"><p className="alert error">{error}</p></main>
  if (!profile) return <main className="container narrow"><p className="muted">Завантаження...</p></main>

  return (
    <main className="container narrow">
      <section className="card">
        <h1>{profile.player.username}</h1>
        <p className="muted">
          У грі з {formatDate(profile.player.createdAt)}
          {profile.player.role === 'ADMIN' && <span className="badge">адміністратор</span>}
        </p>
        {editing ? (
          <form onSubmit={save} className="form">
            <label>
              Про себе
              <textarea value={bio} maxLength={200} rows={3} onChange={(e) => setBio(e.target.value)} />
            </label>
            <div className="row">
              <button className="btn btn-play" disabled={saving}>
                {saving ? 'Збереження...' : 'Зберегти'}
              </button>
              <button type="button" className="btn btn-ghost" onClick={() => setEditing(false)}>
                Скасувати
              </button>
            </div>
          </form>
        ) : (
          <>
            {profile.player.bio && <p className="bio">{profile.player.bio}</p>}
            {isMe && (
              <button className="btn btn-ghost btn-small" onClick={() => setEditing(true)}>
                Редагувати опис
              </button>
            )}
          </>
        )}
      </section>

      <section className="grid-3 stats">
        <div className="card stat">
          <span className="stat-value">{profile.bestScore}</span>
          <span>рекорд</span>
        </div>
        <div className="card stat">
          <span className="stat-value">{profile.games}</span>
          <span>ігор</span>
        </div>
        <div className="card stat">
          <span className="stat-value">{profile.rank > 0 ? `#${profile.rank}` : '-'}</span>
          <span>місце</span>
        </div>
      </section>

      <section className="card">
        <h2>Останні забіги</h2>
        {profile.recent.length === 0 ? (
          <p className="muted">Ще немає жодного забігу.</p>
        ) : (
          <table className="board">
            <thead>
              <tr>
                <th>Дата</th>
                <th>Рахунок</th>
                <th>Тривалість</th>
              </tr>
            </thead>
            <tbody>
              {profile.recent.map((s) => (
                <tr key={s.id}>
                  <td>{formatDateTime(s.createdAt)}</td>
                  <td>
                    <strong>{s.score}</strong>
                  </td>
                  <td>{formatDuration(s.durationMs)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </main>
  )
}
