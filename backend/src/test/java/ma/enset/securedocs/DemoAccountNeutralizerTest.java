package ma.enset.securedocs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import ma.enset.securedocs.config.DemoAccountNeutralizer;
import ma.enset.securedocs.user.Role;
import ma.enset.securedocs.user.User;
import ma.enset.securedocs.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * V-08 : hors profil demo, le neutraliseur remplace le mot de passe des comptes de demo
 * presents par une valeur aleatoire ; l'ancien mot de passe ne correspond plus.
 */
class DemoAccountNeutralizerTest {

    @Test
    void scramblesExistingDemoAccountPasswords() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        UserRepository users = mock(UserRepository.class);
        String ancien = "ancien-mdp-de-demo-placeholder";
        User admin = new User("admin@example.test", encoder.encode(ancien), Role.ADMIN);
        when(users.findByEmail("admin@example.test")).thenReturn(Optional.of(admin));
        when(users.findByEmail("alice@example.test")).thenReturn(Optional.empty());
        when(users.findByEmail("bob@example.test")).thenReturn(Optional.empty());

        new DemoAccountNeutralizer(users, encoder).run();

        assertFalse(encoder.matches(ancien, admin.getPasswordHash()));
        verify(users).save(admin);
    }
}
