package ma.enset.securedocs;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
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
 * Normal behaviour of the API. These tests must pass both before and after the security fixes.
 * Each test is rolled back, so the database is left unchanged.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiFunctionalTests {

    private static final String PASSWORD = "test-password-1";

    @Autowired
    private MockMvc mvc;

    @Test
    void registerCreatesUserAccountEvenIfAdminRoleIsRequested() throws Exception {
        // V2 (V-09): la reponse ne contient que l'e-mail (ni id, ni role, ni hash).
        mvc.perform(json(post("/api/auth/register"),
                        "{\"email\":\"New@Test.example\",\"password\":\"" + PASSWORD + "\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email", is("new@test.example")))
                .andExpect(jsonPath("$.role").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        // Le role demande est ignore : a la connexion, le compte est un USER.
        mvc.perform(json(post("/api/auth/login"), credentials("new@test.example", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role", is("USER")));
    }

    @Test
    void registerRejectsInvalidInputAndStillAcceptsExisting() throws Exception {
        mvc.perform(json(post("/api/auth/register"), credentials("not-an-email", PASSWORD)))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/auth/register"), credentials("short@test.example", "short")))
                .andExpect(status().isBadRequest());
        // V2 (V-09): reinscrire un e-mail existant ne renvoie plus 409 (meme reponse qu'un nouvel e-mail).
        register("twice@test.example");
        mvc.perform(json(post("/api/auth/register"), credentials("twice@test.example", PASSWORD)))
                .andExpect(status().isCreated());
    }

    @Test
    void loginRejectsWrongPassword() throws Exception {
        register("carol@test.example");
        mvc.perform(json(post("/api/auth/login"), credentials("carol@test.example", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void apiRequiresToken() throws Exception {
        mvc.perform(get("/api/resources")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/resources").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerManagesOwnDocument() throws Exception {
        String token = register("carol@test.example");
        String created = mvc.perform(json(post("/api/resources"), document("Budget", "Montant fictif")).header(
                        "Authorization", token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.owner", is("carol@test.example")))
                .andReturn().getResponse().getContentAsString();
        String url = "/api/resources/" + JsonPath.read(created, "$.id");

        mvc.perform(get(url).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Montant fictif")));
        mvc.perform(json(put(url), document("Budget 2", "Nouveau")).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Budget 2")));
        mvc.perform(json(put(url), document("", "Nouveau")).header("Authorization", token))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(url).header("Authorization", token)).andExpect(status().isNoContent());
        mvc.perform(get(url).header("Authorization", token)).andExpect(status().isNotFound());
    }

    @Test
    void listAndSearchReturnOwnDocuments() throws Exception {
        String carol = register("carol@test.example");
        String dave = register("dave@test.example");
        create(carol, "Rapport annuel");
        create(carol, "Facture");
        create(dave, "Rapport de Dave");

        mvc.perform(get("/api/resources").header("Authorization", carol))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].owner", everyItem(is("carol@test.example"))));
        mvc.perform(get("/api/resources").param("q", "rapport").header("Authorization", carol))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Rapport annuel")));
    }

    @Test
    void adminListsUsersAndAllDocuments() throws Exception {
        String carol = register("carol@test.example");
        create(carol, "Document de Carol");
        String admin = login("admin@example.test", "admin-demo-123");

        mvc.perform(get("/api/admin/users").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItem("carol@test.example")));
        mvc.perform(get("/api/resources").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].owner", hasItem("carol@test.example")));
    }

    private String register(String email) throws Exception {
        mvc.perform(json(post("/api/auth/register"), credentials(email, PASSWORD)))
                .andExpect(status().isCreated());
        return login(email, PASSWORD);
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(json(post("/api/auth/login"), credentials(email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }

    private void create(String token, String title) throws Exception {
        mvc.perform(json(post("/api/resources"), document(title, "Contenu fictif")).header("Authorization", token))
                .andExpect(status().isCreated());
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
