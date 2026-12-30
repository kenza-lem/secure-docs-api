# Captures de l'application (navigateur) — v2 (commit 0ccec49)

Captures du fonctionnement normal de l'application React sur `http://localhost:5173`
(aucun code applicatif modifié) :

- `connexion.png` — page de connexion.
- `inscription.png` — formulaire d'inscription.
- `documents.png` — liste « Mes documents » après connexion (utilisateur standard).
- `nouveau-document.png` — création d'un document.
- `admin.png` — vue « Utilisateurs » (profil demo, compte admin) ; e-mails personnels masqués.
- `deconnexion.png` — retour à la connexion après déconnexion.

Captures navigateur rattachées à des tests : `../V-06/capture-02.png` (déconnexion →
jeton inutilisable), `../V-10/capture-02.png` (application rendue sous la CSP stricte),
`../V-24/capture-02.png` (mot de passe trop courant refusé à l'inscription).

Les images `V-xx/capture-01.png` sont des **rejeux par script** (requête/réponse réelles,
masquées) — voir le bandeau en haut de chaque image.

## Note — CSP dev vs build
Ces captures ont été prises sur le **build de production** servi par `vite preview`
(port 5173, CSP stricte).

Au départ, `npm run dev` affichait une page blanche : la CSP stricte (`script-src 'self'`)
bloquait le script en ligne injecté par le HMR de Vite. **Corrigé** : la CSP est désormais
assouplie **uniquement pour le serveur de dev** (`'unsafe-inline' 'unsafe-eval'` ajoutés à
`script-src`), tandis que le **build et `vite preview` gardent la CSP stricte**. Détails et
vérification dans `../V-15/notes.md`. Vérifié au navigateur : `npm run dev` et `vite preview`
affichent l'application **sans erreur CSP**.
