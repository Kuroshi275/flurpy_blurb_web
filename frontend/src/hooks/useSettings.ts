import { useCallback, useState } from 'react'
import { storage, type Settings } from '../lib/storage'

/** Налаштування користувача, збережені в localStorage. */
export function useSettings() {
  const [settings, setSettingsState] = useState<Settings>(() => storage.getSettings())

  const update = useCallback((patch: Partial<Settings>) => {
    setSettingsState((prev) => {
      const next = { ...prev, ...patch }
      storage.setSettings(next)
      return next
    })
  }, [])

  return { settings, update }
}
