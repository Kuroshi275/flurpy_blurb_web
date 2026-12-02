import { Link, NavLink } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { SITE_URL } from '../config'

export function NavBar() {
  const { player, logout } = useAuth()
  return (
    <header className="topbar">
      <div className="container topbar-row">
        <Link to="/" className="logo">
          <img src="/img/bird.png" alt="" width={40} height={25} />
          <span>Flurpy Blurb</span>
        </Link>
        <nav className="nav">
          <NavLink to="/play">Грати</NavLink>
          <NavLink to="/leaderboard">Рекорди</NavLink>
          <NavLink to="/settings">Налаштування</NavLink>
          <a href={`${SITE_URL}/news`}>Новини</a>
        </nav>
        <div className="nav-user">
          {player ? (
            <>
              <Link to={`/players/${player.username}`} className="nav-username">
                {player.username}
              </Link>
              <button className="btn btn-ghost btn-small" onClick={logout}>
                Вийти
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-ghost btn-small">
                Увійти
              </Link>
              <Link to="/register" className="btn btn-play btn-small">
                Реєстрація
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  )
}
