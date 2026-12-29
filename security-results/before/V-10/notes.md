# V-10 : XSS stockée

- **Catégorie OWASP :** A03:2021 Injection (ASVS V3.2.2, V3.4.3)
- **Endpoint :** `POST /api/resources`, affichage dans l'interface
- **Compte utilisé :** compte USER personnel
- **Étapes :** document contenant `<img src=x onerror=alert(1)>`, puis ouverture dans le navigateur.
- **Résultat obtenu :** `201`, texte affiché tel quel, aucune alerte.
- **Conclusion :** non confirmée (React échappe le texte). L'API stocke quand même la balise.
- **Impact et gravité :** vol du jeton si l'échappement était contourné. Moyenne.
- **Correction proposée :** garder l'échappement, ajouter une CSP.
- **Résultat après correction :** à remplir.

## Captures

![V-10-affichage.png](V-10-affichage.png)

![V-10-creation.png](V-10-creation.png)

