package ma.enset.securedocs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ma.enset.securedocs.config.DemoData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

/**
 * V-08 : les comptes de demonstration ne sont crees que sous le profil "demo".
 * Ici le profil "demo" n'est pas actif, donc le bean DemoData ne doit pas exister.
 */
@SpringBootTest
@ActiveProfiles("nodemo")
class V08DemoProfileTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void demoDataIsAbsentWithoutDemoProfile() {
        assertEquals(0, context.getBeanNamesForType(DemoData.class).length);
    }
}
