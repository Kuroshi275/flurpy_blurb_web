import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Слухаємо IPv4, щоб працювала і адреса flurpy.local (127.0.0.1 у файлі hosts)
    host: '127.0.0.1',
    // Vite за замовчуванням відкриває сайт лише за адресою localhost
    allowedHosts: ['flurpy.local'],
    // У режимі розробки запити /api/* перенаправляються на Spring Boot,
    // тому браузер бачить один домен і CORS не потрібен.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
