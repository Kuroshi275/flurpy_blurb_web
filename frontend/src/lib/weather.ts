import { KYIV } from '../config'
import { storage } from './storage'

/**
 * Погода в Києві з публічного API Open-Meteo (https://open-meteo.com) - без ключа.
 * Відповідь кешується в localStorage на 30 хвилин, щоб не робити зайвих запитів.
 */

export interface Weather {
  temperature: number
  windSpeed: number
  weatherCode: number
  isDay: boolean
  time: string
}

const CACHE_TTL_MS = 30 * 60 * 1000

interface OpenMeteoResponse {
  current: {
    time: string
    temperature_2m: number
    weather_code: number
    is_day: number
    wind_speed_10m: number
  }
}

export async function fetchKyivWeather(force = false): Promise<Weather> {
  const cached = storage.getWeatherCache()
  if (!force && cached && Date.now() - cached.fetchedAt < CACHE_TTL_MS) {
    return cached.data as Weather
  }

  const url =
    `https://api.open-meteo.com/v1/forecast?latitude=${KYIV.latitude}&longitude=${KYIV.longitude}` +
    '&current=temperature_2m,weather_code,is_day,wind_speed_10m&timezone=Europe%2FKyiv'
  const response = await fetch(url)
  if (!response.ok) {
    throw new Error(`Open-Meteo: ${response.status}`)
  }
  const json = (await response.json()) as OpenMeteoResponse
  const weather: Weather = {
    temperature: json.current.temperature_2m,
    windSpeed: json.current.wind_speed_10m,
    weatherCode: json.current.weather_code,
    isDay: json.current.is_day === 1,
    time: json.current.time,
  }
  storage.setWeatherCache({ fetchedAt: Date.now(), data: weather })
  return weather
}

/** Опис погоди за кодом WMO (так кодує погоду Open-Meteo). */
export function describeWeather(code: number): { text: string; icon: string } {
  if (code === 0) return { text: 'Ясно', icon: '☀️' }
  if (code <= 2) return { text: 'Мінлива хмарність', icon: '⛅' }
  if (code === 3) return { text: 'Похмуро', icon: '☁️' }
  if (code === 45 || code === 48) return { text: 'Туман', icon: '🌫️' }
  if (code >= 51 && code <= 57) return { text: 'Мряка', icon: '🌦️' }
  if (code >= 61 && code <= 67) return { text: 'Дощ', icon: '🌧️' }
  if (code >= 71 && code <= 77) return { text: 'Сніг', icon: '🌨️' }
  if (code >= 80 && code <= 82) return { text: 'Злива', icon: '🌧️' }
  if (code >= 85 && code <= 86) return { text: 'Снігопад', icon: '❄️' }
  if (code >= 95) return { text: 'Гроза', icon: '⛈️' }
  return { text: 'Невідомо', icon: '🌡️' }
}
