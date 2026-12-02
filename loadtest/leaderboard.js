// ЛР4. Навантажувальний тест читання: таблиця рекордів і статистика.
// Запуск:  k6 run -e BASE_URL=http://localhost:8080 loadtest/leaderboard.js
// Для хостингу: k6 run -e BASE_URL=https://твій-бекенд.onrender.com loadtest/leaderboard.js
import http from 'k6/http'
import { check, sleep } from 'k6'

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080'

export const options = {
  // Поступово 10 -> 50 -> 100 одночасних "гравців"
  stages: [
    { duration: '20s', target: 10 },
    { duration: '30s', target: 50 },
    { duration: '30s', target: 100 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],      // менше 1% помилок
    http_req_duration: ['p(95)<800'],    // 95% запитів швидші за 800 мс
  },
}

const PERIODS = ['day', 'week', 'all']

export default function () {
  const period = PERIODS[Math.floor(Math.random() * PERIODS.length)]
  const board = http.get(`${BASE_URL}/api/leaderboard?period=${period}&size=20`, { tags: { name: 'leaderboard' } })
  check(board, { 'leaderboard 200': (r) => r.status === 200 })

  const stats = http.get(`${BASE_URL}/api/stats`, { tags: { name: 'stats' } })
  check(stats, { 'stats 200': (r) => r.status === 200 })

  sleep(1)
}
