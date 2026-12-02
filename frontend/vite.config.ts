import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // У режимі розробки запити /api/* перенаправляються на Spring Boot,
    // тому браузер бачить один домен і CORS не потрібен.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
