// ЛР4. Навантажувальний тест запису: "багато гравців одночасно завершили гру".
// Кожен віртуальний користувач реєструється, потім у циклі: POST /api/runs -> гра -> POST /api/scores.
// Запуск:  k6 run -e BASE_URL=http://localhost:8080 loadtest/submit-scores.js
import http from 'k6/http'
import { check, sleep } from 'k6'

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080'
const JSON_HEADERS = { 'Content-Type': 'application/json' }

export const options = {
  stages: [
    { duration: '20s', target: 10 },
    { duration: '40s', target: 50 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.02'],
    'http_req_duration{name:submit}': ['p(95)<1000'],
  },
}

// Токен свій у кожного віртуального користувача (змінна модуля живе в межах VU)
let token = null

function ensureLoggedIn() {
  if (token) return
  const username = `k6_${__VU}_${Date.now() % 100000}`
  const res = http.post(
    `${BASE_URL}/api/auth/register`,
    JSON.stringify({ username, password: 'loadtest123' }),
    { headers: JSON_HEADERS, tags: { name: 'register' } },
  )
  check(res, { 'register 201': (r) => r.status === 201 })
  token = res.json('token')
}

export default function () {
  ensureLoggedIn()
  const auth = { headers: { ...JSON_HEADERS, Authorization: `Bearer ${token}` } }

  const run = http.post(`${BASE_URL}/api/runs`, null, { ...auth, tags: { name: 'run' } })
  check(run, { 'run 201': (r) => r.status === 201 })

  // "Гра" триває 2 секунди - за цей час реально набрати до ~4 очок (інакше античит відхилить)
  sleep(2)
  const score = Math.floor(Math.random() * 4)
  const submit = http.post(
    `${BASE_URL}/api/scores`,
    JSON.stringify({ runId: run.json('runId'), score, durationMs: 1900 }),
    { ...auth, tags: { name: 'submit' } },
  )
  check(submit, { 'submit 201': (r) => r.status === 201 })

  sleep(1)
}
