package ma.enset.securedocs.auth;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * V2 (V-06): liste des jetons revoques a la deconnexion. On garde seulement
 * l'identifiant du jeton (jti) et sa date d'expiration, jamais le jeton lui-meme.
 * En memoire : suffisant pour un usage local a un seul noeud.
 */
@Component
public class TokenDenylist {

    private final Map<String, Instant> denied = new ConcurrentHashMap<>();

    /** Revoque un jeton jusqu'a son expiration. */
    public void deny(String jti, Instant expiresAt) {
        if (jti != null && expiresAt != null) {
            denied.put(jti, expiresAt);
        }
    }

    /** Vrai si le jeton est revoque et pas encore expire. */
    public boolean isDenied(String jti) {
        if (jti == null) {
            return false;
        }
        Instant expiresAt = denied.get(jti);
        if (expiresAt == null) {
            return false;
        }
        if (expiresAt.isBefore(Instant.now())) {
            denied.remove(jti);
            return false;
        }
        return true;
    }
}
