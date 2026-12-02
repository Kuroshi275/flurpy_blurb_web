import { ApiError } from '../api/client'
import { gameApi } from '../api/endpoints'
import { storage, type PendingScore } from './storage'

/** Додати результат у чергу (немає мережі) - буде відправлено пізніше. */
export function queueScore(item: PendingScore) {
  storage.setPending([...storage.getPending(), item])
}

/** Спробувати відправити все з черги. Повертає кількість успішно відправлених. */
export async function flushPendingScores(): Promise<number> {
  const pending = storage.getPending()
  if (pending.length === 0) return 0

  const stillPending: PendingScore[] = []
  let sent = 0
  for (const item of pending) {
    try {
      await gameApi.submitScore(item.runId, item.score, item.durationMs)
      sent++
    } catch (e) {
      // Мережа досі недоступна - лишаємо в черзі; інші помилки (422, 409) - викидаємо, повтор не допоможе
      if (e instanceof ApiError && e.isNetworkError) {
        stillPending.push(item)
      }
    }
  }
  storage.setPending(stillPending)
  return sent
}
