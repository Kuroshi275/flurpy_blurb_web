import { describeWeather, type Weather } from '../lib/weather'

/** Поточна погода в Києві (дані з публічного API, див. lib/weather.ts). */
export function WeatherWidget({ weather }: { weather: Weather | null }) {
  if (!weather) {
    return (
      <div className="card weather">
        <h3>Погода над Києвом</h3>
        <p className="muted">Завантаження...</p>
      </div>
    )
  }
  const { text, icon } = describeWeather(weather.weatherCode)
  return (
    <div className={`card weather ${weather.isDay ? 'day' : 'night'}`}>
      <h3>Погода над Києвом</h3>
      <div className="weather-row">
        <span className="weather-icon">{weather.isDay ? icon : '🌙'}</span>
        <div>
          <div className="weather-temp">{Math.round(weather.temperature)}°C</div>
          <div>
            {text}, вітер {Math.round(weather.windSpeed)} км/год
          </div>
        </div>
      </div>
    </div>
  )
}
