import { useState } from 'react'
import { useSettings } from '../hooks/useSettings'
import { storage } from '../lib/storage'

/** Налаштування зберігаються в localStorage і діють лише в цьому браузері. */
export function SettingsPage() {
  const { settings, update } = useSettings()
  const [message, setMessage] = useState<string | null>(null)
  const pendingCount = storage.getPending().length

  return (
    <main className="container narrow">
      <section className="card">
        <h1>Налаштування</h1>
        <p className="muted">Зберігаються лише в цьому браузері (localStorage).</p>

        <label className="toggle">
          <input type="checkbox" checked={settings.autoSubmit} onChange={(e) => update({ autoSubmit: e.target.checked })} />
          <span>
            <strong>Відправляти результати на сервер</strong>
            <small>Якщо вимкнено, рекорди зберігаються лише локально.</small>
          </span>
        </label>
      </section>

      <section className="card">
        <h2>Локальні дані</h2>
        <p>
          Результатів у черзі на відправку: <strong>{pendingCount}</strong>
        </p>
        <div className="row">
          <button
            className="btn btn-ghost"
            onClick={() => {
              storage.clearHistory()
              storage.setLocalBest(0)
              setMessage('Історію забігів і локальний рекорд очищено')
            }}
          >
            Очистити історію забігів
          </button>
        </div>
        {message && <p className="alert success">{message}</p>}
      </section>
    </main>
  )
}
