import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { SITE_URL } from '../config'

function useRedirectTarget() {
  const location = useLocation()
  return (location.state as { from?: string } | null)?.from ?? '/play'
}

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const target = useRedirectTarget()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await login(username.trim(), password)
      navigate(target, { replace: true })
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Помилка входу')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="container auth-box">
      <section className="card">
        <h1>Вхід</h1>
        {error && <p className="alert error">{error}</p>}
        <form onSubmit={submit} className="form">
          <label>
            Нік
            <input value={username} onChange={(e) => setUsername(e.target.value)} required autoFocus autoComplete="username" />
          </label>
          <label>
            Пароль
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              autoComplete="current-password"
            />
          </label>
          <button className="btn btn-play" disabled={busy}>
            {busy ? 'Вхід...' : 'Увійти'}
          </button>
        </form>
        <p className="muted">
          Немає акаунта? <Link to="/register">Зареєструватися</Link>
        </p>
        <p className="muted small">
          Входив на <a href={SITE_URL}>сайті</a> через GitHub? У грі поки потрібен нік і пароль.
        </p>
      </section>
    </main>
  )
}

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    if (password !== confirm) {
      setError('Паролі не збігаються')
      return
    }
    setBusy(true)
    setError(null)
    try {
      await register(username.trim(), password, email.trim() || undefined)
      navigate('/play', { replace: true })
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Помилка реєстрації')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="container auth-box">
      <section className="card">
        <h1>Реєстрація</h1>
        {error && <p className="alert error">{error}</p>}
        <form onSubmit={submit} className="form">
          <label>
            Нік
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              pattern="[A-Za-z0-9_]{3,20}"
              title="3-20 символів: латиниця, цифри, _"
              autoComplete="username"
            />
          </label>
          <label>
            Email (необов'язково)
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="email" />
          </label>
          <label>
            Пароль
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              minLength={6}
              autoComplete="new-password"
            />
          </label>
          <label>
            Повтор пароля
            <input
              type="password"
              value={confirm}
              onChange={(e) => setConfirm(e.target.value)}
              required
              autoComplete="new-password"
            />
          </label>
          <button className="btn btn-play" disabled={busy}>
            {busy ? 'Створення...' : 'Створити акаунт'}
          </button>
        </form>
        <p className="muted">
          Вже є акаунт? <Link to="/login">Увійти</Link>
        </p>
      </section>
    </main>
  )
}
