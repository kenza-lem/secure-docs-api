package ma.enset.securedocs.config;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import ma.enset.securedocs.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * V2 (V-08): hors du profil "demo", neutralise au demarrage les comptes de demonstration
 * qui seraient presents dans la base (herites d'un amorcage demo). Leur mot de passe est
 * remplace par une valeur aleatoire jamais affichee ni journalisee. Aucune suppression :
 * les comptes restent, mais l'ancien mot de passe de demo ne fonctionne plus.
 */
@Component
@Profile("!demo")
public class DemoAccountNeutralizer implements CommandLineRunner {

    private static final List<String> DEMO_EMAILS =
            List.of("alice@example.test", "bob@example.test", "admin@example.test");

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public DemoAccountNeutralizer(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (String email : DEMO_EMAILS) {
            users.findByEmail(email).ifPresent(user -> {
                user.setPasswordHash(passwordEncoder.encode(newRandomSecret()));
                users.save(user);
            });
        }
    }

    private String newRandomSecret() {
        byte[] buffer = new byte[32];
        random.nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }
}
