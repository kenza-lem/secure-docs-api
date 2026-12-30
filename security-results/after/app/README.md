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

## Note (à signaler)
En mode développement (`npm run dev`), la CSP stricte ajoutée en v2 (`script-src 'self'`)
bloque le script en ligne injecté par Vite : l'application ne s'affiche pas. Les captures
ont donc été prises sur le **build de production** servi par `vite preview` (port 5173,
mêmes en-têtes de sécurité, pas de script en ligne), sans modifier le code.
