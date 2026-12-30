package ma.enset.securedocs;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests des corrections de securite (v2). Chaque test rejoue une faille de la v1 et
 * verifie qu'elle est corrigee. Les tests sont annules a la fin (donnees inchangees).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityFixTests {

    private static final String PASSWORD = "test-password-1";

    // Ancienne cle d'exemple de la v1 (publique, pas un secret) : un jeton signe avec elle doit etre refuse.
    private static final String OLD_V1_KEY = "a-string-secret-at-least-256-bits-long";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtDecoder jwtDecoder;

    // V-01 / V-02 : un utilisateur ne peut ni lire, ni modifier, ni supprimer le document d'un autre.
    @Test
    void userCannotReachAnotherUsersDocument() throws Exception {
        String alice = register("alice-fix@test.example");
        String bob = register("bob-fix@test.example");
        String created = mvc.perform(json(post("/api/resources"), document("Doc d'Alice", "secret"))
                        .header("Authorization", alice))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = "/api/resources/" + JsonPath.read(created, "$.id");

        // V-01 : lecture refusee (404, aucun contenu).
        mvc.perform(get(url).header("Authorization", bob)).andExpect(status().isNotFound());
        // V-02 : ecriture et suppression refusees (404).
        mvc.perform(json(put(url), document("Pirate", "modifie")).header("Authorization", bob))
                .andExpect(status().isNotFound());
        mvc.perform(delete(url).header("Authorization", bob)).andExpect(status().isNotFound());

        // Le proprietaire garde l'acces, le document est intact.
        mvc.perform(get(url).header("Authorization", alice))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Doc d'Alice")));
    }

    // V-03 : seules les personnes ADMIN peuvent lister les comptes.
    @Test
    void onlyAdminCanListUsers() throws Exception {
        String user = register("user-admincheck@test.example");
        mvc.perform(get("/api/admin/users").header("Authorization", user)).andExpect(status().isForbidden());

        String admin = login("admin@example.test", "admin-demo-123");
        mvc.perform(get("/api/admin/users").header("Authorization", admin)).andExpect(status().isOk());
    }

    // V-04 : la recherche n'est plus injectable (requete parametree).
    @Test
    void searchIsNotSqlInjectable() throws Exception {
        String alice = register("alice-sqli@test.example");
        create(alice, "Rapport annuel");

        // Une apostrophe ne casse plus la requete : 200, pas de 500.
        mvc.perform(get("/api/resources").param("q", "l'ete").header("Authorization", alice))
                .andExpect(status().isOk());
        // Un payload d'injection est traite comme du texte : 200, aucun resultat qui n'est pas a moi.
        mvc.perform(get("/api/resources").param("q", "' OR '1'='1").header("Authorization", alice))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // V-05 : un jeton signe avec l'ancienne cle d'exemple est refuse.
    @Test
    void tokenSignedWithOldKeyIsRejected() throws Exception {
        var oldKey = new SecretKeySpec(OLD_V1_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var oldEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(oldKey));
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("1").issuedAt(now).expiresAt(now.plusSeconds(600))
                .claim("email", "pirate@test.example").claim("role", "ADMIN").build();
        String forged = oldEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mvc.perform(get("/api/resources").header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    // V-06 : le jeton porte une expiration, et il est refuse apres la deconnexion.
    @Test
    void tokenHasExpiryAndIsRejectedAfterLogout() throws Exception {
        String body = mvc.perform(json(post("/api/auth/register"), credentials("logout-fix@test.example", PASSWORD)))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
        body = mvc.perform(json(post("/api/auth/login"), credentials("logout-fix@test.example", PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String raw = JsonPath.read(body, "$.token");
        String token = "Bearer " + raw;

        // Le jeton a bien une date d'expiration.
        assertNotNull(jwtDecoder.decode(raw).getExpiresAt());

        // Il marche...
        mvc.perform(get("/api/resources").header("Authorization", token)).andExpect(status().isOk());
        // ...puis la deconnexion le revoque...
        mvc.perform(post("/api/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());
        // ...et il ne marche plus.
        mvc.perform(get("/api/resources").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    // V-07 : apres plusieurs echecs, la connexion repond 429.
    @Test
    void loginIsRateLimited() throws Exception {
        register("brute07-fix@test.example");
        for (int i = 0; i < 5; i++) {
            mvc.perform(json(post("/api/auth/login"), credentials("brute07-fix@test.example", "mauvais")))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(json(post("/api/auth/login"), credentials("brute07-fix@test.example", "mauvais")))
                .andExpect(status().isTooManyRequests());
        // Pendant la fenetre, meme le bon mot de passe est bloque.
        mvc.perform(json(post("/api/auth/login"), credentials("brute07-fix@test.example", PASSWORD)))
                .andExpect(status().isTooManyRequests());
    }

    // V-09 : l'inscription renvoie la meme reponse, que l'e-mail existe ou non.
    @Test
    void registerDoesNotRevealWhetherEmailExists() throws Exception {
        String first = mvc.perform(json(post("/api/auth/register"), credentials("enum09@test.example", PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.role").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String second = mvc.perform(json(post("/api/auth/register"), credentials("enum09@test.example", PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        assertEquals(first, second);
    }

    // V-10 / V-15 : l'API envoie les en-tetes de securite (nosniff, anti-cadre, CSP, no-store).
    @Test
    void apiSendsSecurityHeaders() throws Exception {
        mvc.perform(get("/api/resources"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    // V-11 : le CORS n'autorise que l'origine du frontend local.
    @Test
    void corsAllowsOnlyTheFrontendOrigin() throws Exception {
        mvc.perform(options("/api/resources")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mvc.perform(options("/api/resources")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    // V-12 : seul /actuator/health est public ; les autres endpoints Actuator sont refuses sans jeton.
    @Test
    void actuatorExposesOnlyHealth() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    // V-13 : les reponses d'erreur ne contiennent ni pile d'appels ni nom de classe.
    @Test
    void errorResponsesHaveNoStackTrace() throws Exception {
        String token = register("err13-fix@test.example");
        mvc.perform(get("/api/resources/999999").header("Authorization", token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist());
    }

    // V-24 : l'inscription refuse les mots de passe trop courants.
    @Test
    void registerRejectsCommonPasswords() throws Exception {
        mvc.perform(json(post("/api/auth/register"), credentials("weak24-fix@test.example", "password123")))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/auth/register"), credentials("strong24-fix@test.example", "ph4re-unique-07x2z")))
                .andExpect(status().isCreated());
    }

    // V-23 : la validation d'entree rejette toujours titre vide et contenu trop long.
    @Test
    void resourceValidationStillRejectsBadInput() throws Exception {
        String token = register("val23-fix@test.example");
        mvc.perform(json(post("/api/resources").header("Authorization", token),
                        "{\"title\":\"\",\"content\":\"ok\"}"))
                .andExpect(status().isBadRequest());
        String tooLong = "a".repeat(10001);
        mvc.perform(json(post("/api/resources").header("Authorization", token),
                        "{\"title\":\"Titre\",\"content\":\"" + tooLong + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/resources").header("Authorization", token),
                        "{\"title\":\"Titre\",\"content\":\"contenu valide\"}"))
                .andExpect(status().isCreated());
    }

    // ---- helpers ----

    private void create(String token, String title) throws Exception {
        mvc.perform(json(post("/api/resources"), document(title, "Contenu fictif")).header("Authorization", token))
                .andExpect(status().isCreated());
    }

    private String register(String email) throws Exception {
        mvc.perform(json(post("/api/auth/register"), credentials(email, PASSWORD)))
                .andExpect(status().is2xxSuccessful());
        return login(email, PASSWORD);
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(json(post("/api/auth/login"), credentials(email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String credentials(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private static String document(String title, String content) {
        return "{\"title\":\"" + title + "\",\"content\":\"" + content + "\"}";
    }
}
