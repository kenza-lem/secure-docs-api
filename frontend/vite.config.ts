import path from 'node:path'
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// V2 (V-10, V-15): en-têtes de sécurité envoyés par le serveur (dev et preview).
// frame-ancestors ne fonctionne qu'en en-tête HTTP, pas en balise meta.
const securityHeaders = {
  'Content-Security-Policy':
    "default-src 'self'; connect-src 'self' http://localhost:8082 ws://localhost:5173; " +
    "img-src 'self' data:; style-src 'self' 'unsafe-inline'; script-src 'self'; " +
    "frame-ancestors 'none'; base-uri 'self'; object-src 'none'",
  'X-Content-Type-Options': 'nosniff',
  'X-Frame-Options': 'DENY',
  'Referrer-Policy': 'no-referrer',
}

export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: { alias: { '@': path.resolve(import.meta.dirname, './src') } },
  // Fixed port, so the API can allow exactly this origin in its CORS settings
  server: { port: 5173, strictPort: true, headers: securityHeaders },
  preview: { port: 5173, strictPort: true, headers: securityHeaders },
  test: { environment: 'jsdom', globals: true, setupFiles: './src/test-setup.ts' },
})
