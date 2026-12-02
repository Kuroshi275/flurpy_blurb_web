/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_URL?: string
  readonly VITE_SITE_URL?: string
  readonly VITE_UNITY_BUILD_URL?: string
  readonly VITE_UNITY_BUILD_NAME?: string
  readonly VITE_UNITY_FILE_SUFFIX?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

/** Екземпляр гри, який повертає createUnityInstance (з <name>.loader.js). */
interface UnityInstance {
  SendMessage(objectName: string, methodName: string, value?: string | number): void
  SetFullscreen(fullscreen: 0 | 1): void
  Quit(): Promise<void>
}

interface UnityConfig {
  dataUrl: string
  frameworkUrl: string
  codeUrl: string
  streamingAssetsUrl?: string
  companyName?: string
  productName?: string
  productVersion?: string
}

interface Window {
  createUnityInstance?: (
    canvas: HTMLCanvasElement,
    config: UnityConfig,
    onProgress?: (progress: number) => void,
  ) => Promise<UnityInstance>

  // Функції, які викликає гра через Assets/Plugins/WebGL/WebBridge.jslib
  onUnityRunStarted?: () => void
  onUnityGameOver?: (score: number, durationMs: number) => void
}
