package ma.enset.securedocs.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import ma.enset.securedocs.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final Duration ttl;

    // V2 (V-06): duree de vie courte, configurable (30 min par defaut).
    public TokenService(JwtEncoder encoder, @Value("${jwt.ttl:PT30M}") Duration ttl) {
        this.encoder = encoder;
        this.ttl = ttl;
    }

    public String createToken(User user) {
        Instant now = Instant.now();
        // V2 (V-06): "exp" pour l'expiration, "jti" pour pouvoir revoquer le jeton a la deconnexion.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
