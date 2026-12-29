package ma.enset.securedocs.config;

import ma.enset.securedocs.resource.Resource;
import ma.enset.securedocs.resource.ResourceRepository;
import ma.enset.securedocs.user.Role;
import ma.enset.securedocs.user.User;
import ma.enset.securedocs.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates fictional accounts and documents when the database is empty.
 * V2 (V-08): only active under the "demo" profile; the passwords come from the environment.
 */
@Component
@Profile("demo")
public class DemoData implements CommandLineRunner {

    private final UserRepository users;
    private final ResourceRepository resources;
    private final PasswordEncoder passwordEncoder;
    private final String alicePassword;
    private final String bobPassword;
    private final String adminPassword;

    public DemoData(
            UserRepository users,
            ResourceRepository resources,
            PasswordEncoder passwordEncoder,
            @Value("${demo.alice-password}") String alicePassword,
            @Value("${demo.bob-password}") String bobPassword,
            @Value("${demo.admin-password}") String adminPassword) {
        this.users = users;
        this.resources = resources;
        this.passwordEncoder = passwordEncoder;
        this.alicePassword = alicePassword;
        this.bobPassword = bobPassword;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        User alice = createUser("alice@example.test", alicePassword, Role.USER);
        User bob = createUser("bob@example.test", bobPassword, Role.USER);
        User admin = createUser("admin@example.test", adminPassword, Role.ADMIN);

        resources.save(new Resource("Contrat de stage", "Document fictif d'Alice : gratification 3000 MAD.", alice));
        resources.save(new Resource("Notes personnelles", "Document fictif d'Alice : code du casier 0000.", alice));
        resources.save(new Resource("Bilan médical", "Document fictif de Bob : résultats confidentiels.", bob));
        resources.save(new Resource("Plan d'audit", "Document fictif de l'administrateur.", admin));
    }

    private User createUser(String email, String password, Role role) {
        return users.save(new User(email, passwordEncoder.encode(password), role));
    }
}
