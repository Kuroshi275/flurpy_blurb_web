// Налаштування з .env (див. .env.example). Значення за замовчуванням підходять для локального запуску.

/** Базова адреса API. Порожній рядок = той самий домен (/api/...). */
export const API_URL: string = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '')

/** Адреса сайту на Spring Boot (Thymeleaf). */
export const SITE_URL: string = (import.meta.env.VITE_SITE_URL ?? 'http://localhost:8080').replace(/\/$/, '')

/** Де лежить WebGL-збірка гри. */
/** Координати Києва для погоди. */
export const KYIV = { latitude: 50.45, longitude: 30.52 }

/** Де лежить WebGL-збірка гри. */
export const UNITY_BUILD = {
  baseUrl: (import.meta.env.VITE_UNITY_BUILD_URL ?? '/unity/Build').replace(/\/$/, ''),
  name: import.meta.env.VITE_UNITY_BUILD_NAME ?? 'flurpy',
  suffix: import.meta.env.VITE_UNITY_FILE_SUFFIX ?? '.unityweb',
  companyName: 'DefaultCompany',
  productName: 'Flarpy Blorb',
  productVersion: '1.0',
}
