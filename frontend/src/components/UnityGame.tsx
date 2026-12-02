import { useEffect, useRef, useState } from 'react'
import { UNITY_BUILD } from '../config'

interface Props {
  /** Викликається, коли гра завантажилась - сюди передається екземпляр для SendMessage */
  onLoaded?: (instance: UnityInstance) => void
}

type LoadState = { kind: 'loading'; progress: number } | { kind: 'ready' } | { kind: 'error'; message: string }

/** Скрипт-завантажувач Unity підключається один раз на всю сторінку. */
let loaderPromise: Promise<void> | null = null

function loadUnityLoader(src: string): Promise<void> {
  if (window.createUnityInstance) return Promise.resolve()
  if (loaderPromise) return loaderPromise
  loaderPromise = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = src
    script.async = true
    script.onload = () => resolve()
    script.onerror = () => {
      loaderPromise = null
      script.remove()
      reject(new Error('not-found'))
    }
    document.body.appendChild(script)
  })
  return loaderPromise
}

/**
 * Вбудовує WebGL-збірку Unity у сторінку.
 * Файли збірки мають лежати в public/unity/Build (див. README).
 */
export function UnityGame({ onLoaded }: Props) {
  const canvasRef = useRef<HTMLCanvasElement>(null)
  const [state, setState] = useState<LoadState>({ kind: 'loading', progress: 0 })
  const onLoadedRef = useRef(onLoaded)
  useEffect(() => {
    onLoadedRef.current = onLoaded
  })

  useEffect(() => {
    const { baseUrl, name, suffix } = UNITY_BUILD
    let instance: UnityInstance | null = null
    let cancelled = false

    loadUnityLoader(`${baseUrl}/${name}.loader.js`)
      .then(() => {
        if (cancelled || !canvasRef.current || !window.createUnityInstance) return
        return window.createUnityInstance(
          canvasRef.current,
          {
            dataUrl: `${baseUrl}/${name}.data${suffix}`,
            frameworkUrl: `${baseUrl}/${name}.framework.js${suffix}`,
            codeUrl: `${baseUrl}/${name}.wasm${suffix}`,
            streamingAssetsUrl: 'StreamingAssets',
            companyName: UNITY_BUILD.companyName,
            productName: UNITY_BUILD.productName,
            productVersion: UNITY_BUILD.productVersion,
          },
          (progress) => !cancelled && setState({ kind: 'loading', progress }),
        )
      })
      .then((created) => {
        if (!created) return
        instance = created
        if (cancelled) {
          void created.Quit()
          return
        }
        setState({ kind: 'ready' })
        onLoadedRef.current?.(created)
      })
      .catch((e: Error) => {
        if (cancelled) return
        setState({
          kind: 'error',
          message:
            e.message === 'not-found'
              ? `Збірку гри не знайдено (${baseUrl}/${name}.loader.js). Збери гру в Unity під Web і скопіюй файли - див. README.`
              : `Гра не запустилась: ${e.message ?? e}`,
        })
      })

    return () => {
      cancelled = true
      if (instance) {
        void instance.Quit()
      }
    }
  }, [])

  return (
    <div className="unity-frame">
      <canvas ref={canvasRef} id="unity-canvas" tabIndex={-1} className="unity-canvas" />
      {state.kind === 'loading' && (
        <div className="unity-overlay">
          <img src="/img/bird.png" alt="" className="loading-bird" />
          <div className="progress">
            <div className="progress-bar" style={{ width: `${Math.round(state.progress * 100)}%` }} />
          </div>
          <span>Завантаження гри... {Math.round(state.progress * 100)}%</span>
        </div>
      )}
      {state.kind === 'error' && (
        <div className="unity-overlay error">
          <p>{state.message}</p>
        </div>
      )}
      {state.kind === 'ready' && (
        <button
          className="fullscreen-btn"
          onClick={() => canvasRef.current?.requestFullscreen?.()}
          title="На весь екран"
        >
          ⛶
        </button>
      )}
    </div>
  )
}
