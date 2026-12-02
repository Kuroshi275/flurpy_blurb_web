import { Link } from 'react-router-dom'
import type { LeaderboardEntry } from '../api/types'

export function LeaderboardTable({ rows, highlight }: { rows: LeaderboardEntry[]; highlight?: string }) {
  return (
    <table className="board">
      <thead>
        <tr>
          <th>#</th>
          <th>Гравець</th>
          <th>Рекорд</th>
          <th>Ігор</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr
            key={row.username}
            className={[row.rank <= 3 ? 'podium' : '', row.username === highlight ? 'me' : ''].join(' ').trim()}
          >
            <td>{row.rank}</td>
            <td>
              <Link to={`/players/${row.username}`}>{row.username}</Link>
            </td>
            <td>
              <strong>{row.bestScore}</strong>
            </td>
            <td>{row.games}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
