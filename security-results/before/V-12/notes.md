# V-12 : Actuator public

- **Catégorie OWASP :** A05:2021 Security Misconfiguration (ASVS V13.4.5)
- **Endpoint :** `GET /actuator/env`, `GET /actuator/health`
- **Compte utilisé :** aucun
- **Étapes :** appels sans jeton.
- **Résultat obtenu :** `env` : `200` (valeurs masquées, noms visibles). `health` : `200` sans détail.
- **Conclusion :** confirmée pour `env`, `health` correct.
- **Impact et gravité :** configuration interne visible. Haute.
- **Correction proposée :** exposer seulement `health`.
- **Résultat après correction :** à remplir.

## Captures

![V-12-env.png](V-12-env.png)

![V-12-health.png](V-12-health.png)

