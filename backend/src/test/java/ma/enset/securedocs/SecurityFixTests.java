package ma.enset.securedocs;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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

    @Autowired
    private MockMvc mvc;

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
