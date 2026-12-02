import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { ApiError } from '../api/client'
import { gameApi } from '../api/endpoints'
import type { SubmitScoreResponse } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { UnityGame } from '../components/UnityGame'
import { WeatherWidget } from '../components/WeatherWidget'
import { useSettings } from '../hooks/useSettings'
import { useWeather } from '../hooks/useWeather'
import { queueScore } from '../lib/pendingScores'
import { storage, type RunRecord } from '../lib/storage'
import { formatDuration } from '../lib/format'

type LastResult =
  | { kind: 'saved'; score: number; response: SubmitScoreResponse }
  | { kind: 'local'; score: number; newLocalBest: boolean }
  | { kind: 'pending'; score: number }
  | { kind: 'rejected'; score: number; reason: string }

/**
 * Сторінка гри. Події з Unity (WebBridge.jslib) -> React -> REST API:
 *   перший помах крил  -> POST /api/runs   (сервер запам'ятовує час старту)
 *   програш            -> POST /api/scores (сервер перевіряє і зберігає результат)
 */
export function PlayPage() {
  const { player, isLoggedIn } = useAuth()
  const { settings } = useSettings()
  const { weather } = useWeather()

  const unityRef = useRef<UnityInstance | null>(null)
  const runIdRef = useRef<Promise<string | null> | null>(null)
  const [lastResult, setLastResult] = useState<LastResult | null>(null)
  const [history, setHistory] = useState<RunRecord[]>(() => storage.getHistory())
  const [localBest, setLocalBest] = useState(() => storage.getLocalBest())

  // Найсвіжіші значення для обробників, які викликає Unity
  const latest = useRef({ isLoggedIn, autoSubmit: settings.autoSubmit })
  useEffect(() => {
    latest.current = { isLoggedIn, autoSubmit: settings.autoSubmit }
  })

  // ---------- Обробники подій гри ----------
  const handleRunStarted = useCallback(() => {
    if (!latest.current.isLoggedIn || !latest.current.autoSubmit) {
      runIdRef.current = null
      return
    }
    runIdRef.current = gameApi
      .startRun()
      .then((r) => r.runId)
      .catch(() => null)
  }, [])

  const handleGameOver = useCallback(async (score: number, durationMs: number) => {
    const playedAt = new Date().toISOString()

    const newLocalBest = score > storage.getLocalBest()

    const runIdPromise = runIdRef.current
    runIdRef.current = null

    const record = (status: RunRecord['status']) => {
      storage.addToHistory({ score, durationMs, playedAt, status })
      setHistory(storage.getHistory())
      // Відхилений сервером результат не вважається рекордом
      if (newLocalBest && status !== 'rejected') {
        storage.setLocalBest(score)
        setLocalBest(score)
      }
    }

    if (!runIdPromise) {
      record('local')
      setLastResult({ kind: 'local', score, newLocalBest })
      return
    }

    const runId = await runIdPromise
    if (!runId) {
      // Забіг не вдалося зареєструвати на сервері (немає мережі на старті)
      record('local')
      setLastResult({ kind: 'local', score, newLocalBest })
      return
    }

    try {
      const response = await gameApi.submitScore(runId, score, durationMs)
      record('saved')
      setLastResult({ kind: 'saved', score, response })
    } catch (e) {
      if (e instanceof ApiError && e.isNetworkError) {
        queueScore({ runId, score, durationMs, playedAt })
        record('pending')
        setLastResult({ kind: 'pending', score })
      } else {
        record('rejected')
        setLastResult({ kind: 'rejected', score, reason: e instanceof Error ? e.message : 'Помилка' })
      }
    }
  }, [])

  // Реєструємо глобальні функції, які викликає WebBridge.jslib
  useEffect(() => {
    window.onUnityRunStarted = handleRunStarted
    window.onUnityGameOver = (score, durationMs) => void handleGameOver(score, durationMs)
    return () => {
      window.onUnityRunStarted = undefined
      window.onUnityGameOver = undefined
    }
  }, [handleRunStarted, handleGameOver])

  const handleLoaded = useCallback((instance: UnityInstance) => {
    unityRef.current = instance
  }, [])

  return (
    <div className="play-layout">
      <section className="play-main">
        <UnityGame onLoaded={handleLoaded} />
        <p className="muted small controls-hint">
          <kbd>Пробіл</kbd> - помах крилами · <kbd>ЛКМ</kbd> - ракета · <kbd>Esc</kbd> - пауза. Клікни по грі, щоб
          вона отримала фокус.
        </p>
      </section>

      <aside className="play-side">
        <div className="card">
          {isLoggedIn ? (
            <p>
              Граєш як <strong>{player?.username}</strong>.{' '}
              {settings.autoSubmit ? 'Результати зберігаються на сервері.' : 'Відправку результатів вимкнено в налаштуваннях.'}
            </p>
          ) : (
            <p>
              <Link to="/login">Увійди</Link>, щоб твої рекорди потрапили в загальну таблицю. Зараз результати
              зберігаються лише в цьому браузері.
            </p>
          )}
        </div>

        {lastResult && <ResultCard result={lastResult} />}

        <div className="card">
          <h3>Мій рекорд у цьому браузері</h3>
          <div className="big-number">{localBest}</div>
        </div>

        <WeatherWidget weather={weather} />

        <div className="card">
          <h3>Останні забіги</h3>
          {history.length === 0 ? (
            <p className="muted">Ще не грав у цьому браузері.</p>
          ) : (
            <ul className="history">
              {history.slice(0, 8).map((run) => (
                <li key={run.playedAt}>
                  <strong>{run.score}</strong>
                  <span className="muted">{formatDuration(run.durationMs)}</span>
                  <span className={`status status-${run.status}`}>{STATUS_LABEL[run.status]}</span>
                </li>
              ))}
            </ul>
          )}
        </div>
      </aside>
    </div>
  )
}

const STATUS_LABEL: Record<RunRecord['status'], string> = {
  saved: 'на сервері',
  pending: 'в черзі',
  local: 'локально',
  rejected: 'відхилено',
}

function ResultCard({ result }: { result: LastResult }) {
  switch (result.kind) {
    case 'saved':
      return (
        <div className="card result-card">
          <h3>Результат: {result.score}</h3>
          {result.response.newPersonalBest && <p className="highlight">Новий особистий рекорд!</p>}
          <p>
            Твій рекорд: <strong>{result.response.personalBest}</strong> · місце в рейтингу:{' '}
            <strong>#{result.response.rank}</strong>
          </p>
          <Link to="/leaderboard">Таблиця рекордів →</Link>
        </div>
      )
    case 'local':
      return (
        <div className="card result-card">
          <h3>Результат: {result.score}</h3>
          {result.newLocalBest && <p className="highlight">Новий рекорд у цьому браузері!</p>}
          <p className="muted">Збережено лише локально.</p>
        </div>
      )
    case 'pending':
      return (
        <div className="card result-card">
          <h3>Результат: {result.score}</h3>
          <p className="muted">Немає зв'язку з сервером. Результат відправиться автоматично, щойно з'явиться мережа.</p>
        </div>
      )
    case 'rejected':
      return (
        <div className="card result-card rejected">
          <h3>Результат: {result.score}</h3>
          <p>Сервер не прийняв результат: {result.reason}</p>
        </div>
      )
  }
}
