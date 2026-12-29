package ma.enset.securedocs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ma.enset.securedocs.config.DemoAccountNeutralizer;
import ma.enset.securedocs.config.DemoData;
import ma.enset.securedocs.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * V-08 : hors profil "demo", aucun compte de demo n'est cree (DemoData absent) et le
 * neutraliseur de comptes de demo est actif. Le depot est mocke pour ne pas toucher la base.
 */
@SpringBootTest
@ActiveProfiles("nodemo")
class V08DemoProfileTest {

    @Autowired
    private ApplicationContext context;

    // Mocke pour que le neutraliseur ne modifie pas la base reelle pendant ce test.
    @MockitoBean
    private UserRepository userRepository;

    @Test
    void demoDataIsAbsentButNeutralizerIsActiveWithoutDemoProfile() {
        assertEquals(0, context.getBeanNamesForType(DemoData.class).length);
        assertEquals(1, context.getBeanNamesForType(DemoAccountNeutralizer.class).length);
    }
}
