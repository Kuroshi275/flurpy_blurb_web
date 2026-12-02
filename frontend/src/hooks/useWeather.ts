import { useEffect, useState } from 'react'
import { fetchKyivWeather, type Weather } from '../lib/weather'

export function useWeather(enabled = true) {
  const [weather, setWeather] = useState<Weather | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!enabled) return
    let cancelled = false
    fetchKyivWeather()
      .then((w) => !cancelled && setWeather(w))
      .catch(() => !cancelled && setError('Не вдалося отримати погоду'))
    return () => {
      cancelled = true
    }
  }, [enabled])

  return { weather, error }
}
