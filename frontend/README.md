# Secure Docs, interface web

React, TypeScript, Vite, Tailwind CSS et shadcn/ui.

## Démarrage (PowerShell)

L'API doit tourner sur http://localhost:8082 (voir le README à la racine).

```powershell
cd frontend
npm install
npm run dev
```

Ouvrir http://localhost:5173. Pour une autre adresse d'API, définir `VITE_API_URL`
avant `npm run dev`.

## Vérifications

```powershell
npm test
npm run lint
npm run build
```

## À savoir

- Le menu « Utilisateurs » est masqué aux non-administrateurs, mais seul le contrôle
  fait par l'API protège réellement les données.
- Le jeton est gardé dans `sessionStorage` : il disparaît à la déconnexion ou à la
  fermeture de l'onglet. Depuis la v2, l'API le révoque aussi à la déconnexion.
