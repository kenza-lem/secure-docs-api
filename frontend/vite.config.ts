import path from 'node:path'
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// V2 (V-10, V-15): en-têtes de sécurité. frame-ancestors ne fonctionne qu'en
// en-tête HTTP, pas en balise meta.
// CSP STRICTE : utilisée par le build de production et `vite preview` (référence).
const SCRIPT_SRC_STRICT = "script-src 'self'"
const strictHeaders = {
  'Content-Security-Policy':
    "default-src 'self'; connect-src 'self' http://localhost:8082 ws://localhost:5173; " +
    "img-src 'self' data:; style-src 'self' 'unsafe-inline'; " + SCRIPT_SRC_STRICT + "; " +
    "frame-ancestors 'none'; base-uri 'self'; object-src 'none'",
  'X-Content-Type-Options': 'nosniff',
  'X-Frame-Options': 'DENY',
  'Referrer-Policy': 'no-referrer',
}

// CSP ASSOUPLIE, uniquement pour le serveur de dev Vite : le HMR et le préambule
// React Fast Refresh injectent un script en ligne (et de l'eval) que 'self' bloquerait,
// d'où la page blanche en `npm run dev`. N'affecte NI le build NI `vite preview`.
const SCRIPT_SRC_DEV = "script-src 'self' 'unsafe-inline' 'unsafe-eval'"
const devHeaders = {
  ...strictHeaders,
  'Content-Security-Policy': strictHeaders['Content-Security-Policy'].replace(
    SCRIPT_SRC_STRICT,
    SCRIPT_SRC_DEV,
  ),
}

// En dev seulement (apply: 'serve'), on assouplit aussi la CSP de la balise meta de
// index.html ; le navigateur applique l'intersection de toutes les CSP, donc la meta
// stricte annulerait sinon l'en-tête assoupli. Le build ne passe pas par ce plugin :
// la balise meta reste stricte.
const devCspMeta = {
  name: 'dev-csp-relax-meta',
  apply: 'serve' as const,
  transformIndexHtml(html: string) {
    return html.replace(SCRIPT_SRC_STRICT, SCRIPT_SRC_DEV)
  },
}

export default defineConfig({
  plugins: [react(), tailwindcss(), devCspMeta],
  resolve: { alias: { '@': path.resolve(import.meta.dirname, './src') } },
  // Fixed port, so the API can allow exactly this origin in its CORS settings
  server: { port: 5173, strictPort: true, headers: devHeaders },
  preview: { port: 5173, strictPort: true, headers: strictHeaders },
  test: { environment: 'jsdom', globals: true, setupFiles: './src/test-setup.ts' },
})
