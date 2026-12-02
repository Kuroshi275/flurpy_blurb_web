/** 83500 -> "1:23" */
export function formatDuration(ms: number): string {
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

/** ISO-дата -> "30.11.2026" */
export function formatDate(iso: string): string {
  return new Date(iso).toLocaleDateString('uk-UA')
}

/** ISO-дата -> "30.11.2026, 14:05" */
export function formatDateTime(iso: string): string {
  return new Date(iso).toLocaleString('uk-UA', { dateStyle: 'short', timeStyle: 'short' })
}
