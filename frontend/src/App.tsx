import { BrowserRouter, Link, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { NavBar } from './components/NavBar'
import { SITE_URL } from './config'
import { LoginPage, RegisterPage } from './pages/AuthPages'
import { HomePage } from './pages/HomePage'
import { LeaderboardPage } from './pages/LeaderboardPage'
import { PlayPage } from './pages/PlayPage'
import { ProfilePage } from './pages/ProfilePage'
import { SettingsPage } from './pages/SettingsPage'

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <NavBar />
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/play" element={<PlayPage />} />
          <Route path="/leaderboard" element={<LeaderboardPage />} />
          <Route path="/players/:username" element={<ProfilePage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/settings" element={<SettingsPage />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
        <footer className="footer">
          <div className="container">
            <span>Flurpy Blurb</span> · <a href={SITE_URL}>Сайт гри</a> · <a href={`${SITE_URL}/swagger-ui.html`}>API</a>
          </div>
        </footer>
      </BrowserRouter>
    </AuthProvider>
  )
}

function NotFound() {
  return (
    <main className="container narrow">
      <section className="card center">
        <h1>404</h1>
        <p>Такої сторінки немає.</p>
        <Link to="/" className="btn btn-play">
          На головну
        </Link>
      </section>
    </main>
  )
}
