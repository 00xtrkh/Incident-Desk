package ma.enset.incidents;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.*;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.time.*;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:workflow", "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.h2.console.enabled=false", "app.token-seconds=300"})
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class IncidentWorkflowTest {
    private static final String PASSWORD = "Atelier-2026!";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired TestClock clock;
    String employee, tech, admin;

    @TestConfiguration
    static class ClockConfig {
        @Bean @Primary TestClock testClock() { return new TestClock(); }
    }
    static class TestClock extends Clock {
        Instant time = Instant.now();
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(time, zone); }
        public Instant instant() { return time; }
    }

    @BeforeEach void connect() throws Exception {
        clock.time = Instant.now();
        employee = login("salma@demo.test");
        tech = login("lina@demo.test");
        admin = login("admin@demo.test");
    }

    private JsonNode call(HttpMethod method, String url, String token, Object body, int expected) throws Exception {
        var req = MockMvcRequestBuilders.request(method, url).accept(MediaType.APPLICATION_JSON);
        if (token != null) req.header("Authorization", "Bearer " + token);
        if (body != null) req.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
        var response = mvc.perform(req).andReturn().getResponse();
        assertEquals(expected, response.getStatus(), method + " " + url + " " +
                (response.getStatus() >= 400 ? response.getContentAsString() : ""));
        if (response.getContentAsByteArray().length == 0) return json.nullNode();
        JsonNode result = json.readTree(response.getContentAsByteArray());
        if (expected >= 400) assertEquals(expected, result.path("status").asInt());
        return result;
    }
    private JsonNode get(String url, String token, int status) throws Exception {
        return call(HttpMethod.GET, url, token, null, status);
    }
    private JsonNode post(String url, String token, Object body, int status) throws Exception {
        return call(HttpMethod.POST, url, token, body, status);
    }
    private JsonNode put(String url, String token, Object body, int status) throws Exception {
        return call(HttpMethod.PUT, url, token, body, status);
    }
    private String login(String email) throws Exception {
        return post("/auth/login", null, Map.of("email", email, "password", PASSWORD), 200).get("token").asText();
    }
    private Map<String,String> registration(String email) {
        return Map.of("fullName", "Compte de recette", "email", email, "password", PASSWORD);
    }
    private String address() { return UUID.randomUUID() + "@demo.test"; }
    private String declare(String author, String title) throws Exception {
        return "/api/incidents/" + post("/api/incidents", author, Map.of("title", title,
                "description", "Deux postes de la salle B12 se déconnectent.", "priority", "HIGH", "category", "NETWORK"), 201).get("id").asLong();
    }

    @Test void s01_missingToken() throws Exception { get("/api/profile", null, 401); }
    @Test void s02_invalidToken() throws Exception { get("/api/profile", "invalide", 401); }
    @Test void s03_expiredToken() throws Exception {
        get("/api/profile", employee, 200);
        clock.time = clock.time.plusSeconds(301);
        get("/api/profile", employee, 401);
    }
    @Test void s04_employeeCannotListUsers() throws Exception { get("/api/admin/users", employee, 403); }
    @Test void s05_employeeCannotReadAnotherDeclaration() throws Exception {
        String other = login("yanis@demo.test");
        get(declare(other, "Portail RH"), employee, 403);
    }
    @Test void s06_technicianNeedsAnAssignment() throws Exception {
        String path = declare(employee, "Incident sans technicien");
        put(path + "/status", tech, Map.of("status", "IN_PROGRESS"), 403);
        post(path + "/comments", tech, Map.of("body", "Diagnostic"), 403);
        get(path, tech, 403);
    }
    @Test void s07_disabledAccountAndPreviouslyIssuedToken() throws Exception {
        String email = address();
        long id = post("/auth/register", null, registration(email), 201).get("id").asLong();
        String token = login(email);
        put("/api/admin/users/" + id + "/disable", admin, null, 200);
        post("/auth/login", null, Map.of("email", email, "password", PASSWORD), 401);
        get("/api/profile", token, 401);
        put("/api/admin/users/" + id + "/enable", admin, null, 200);
        get("/api/profile", token, 401);
        get("/api/profile", login(email), 200);
    }
    @Test void s08_duplicateEmailIgnoresCase() throws Exception {
        post("/auth/register", null, registration("SALMA@DEMO.TEST"), 409);
    }
    @Test void s09_invalidFields() throws Exception {
        var fields = post("/api/incidents", employee, Map.of("title", "", "description", "", "category", "NETWORK"), 400).get("fields");
        assertTrue(fields.has("priority") && fields.has("description") && fields.has("title"));
    }
    @Test void completeIncidentLifecycle() throws Exception {
        String mailA = address(), mailB = address();
        assertEquals("EMPLOYEE", post("/auth/register", null, registration(mailA), 201).get("role").asText());
        post("/auth/register", null, registration(mailB), 201);
        String a = login(mailA), b = login(mailB);
        String path = declare(a, "Coupures réseau en salle B12");
        declare(a, "Courriel suspect reçu au service achats");
        get(declare(b, "Accès au portail RH interrompu"), a, 403);
        assertEquals(2, get("/api/incidents/my", a, 200).size());
        assertTrue(get("/api/incidents", admin, 200).size() >= 3);
        long technicianId = get("/api/profile", tech, 200).get("id").asLong();
        put(path + "/assign/" + technicianId, a, null, 403);
        put(path + "/assign/" + technicianId, admin, null, 200);
        assertTrue(get("/api/incidents/assigned", tech, 200).size() >= 1);
        put(path + "/status", tech, Map.of("status", "IN_PROGRESS"), 200);
        put(path + "/status", tech, Map.of("status", "RESOLVED"), 200);
        post(path + "/comments", tech, Map.of("body", "Cordon remplacé. Liaison stable."), 201);
        var detail = get(path, login(mailA), 200);
        assertEquals("RESOLVED", detail.at("/incident/status").asText());
        assertEquals(4, detail.get("history").size());
        assertEquals("OPEN → IN_PROGRESS", detail.at("/history/2/text").asText());
        assertEquals("Lina Berrada", detail.at("/comments/0/author/fullName").asText());
        put(path + "/status", admin, Map.of("status", "CLOSED"), 200);
        put(path + "/status", tech, Map.of("status", "IN_PROGRESS"), 409);
        assertTrue(get("/api/admin/statistics", admin, 200).get("closed").asInt() >= 1);
    }
    @Test void registrationRejectsRoleAndHidesPassword() throws Exception {
        post("/auth/register", null, Map.of("role","ADMIN","email",address(),
                "fullName","Inscription","password",PASSWORD),400);
        assertFalse(get("/api/profile", employee, 200).has("password"));
        post("/auth/login", null, Map.of("email","salma@demo.test","password","inexact"),401);
        get("/api/incidents/999999", admin, 404);
        put("/api/admin/users/999999/disable", admin, null, 404);
    }
    @Test void changingEmailOrPasswordInvalidatesOldTokens() throws Exception {
        String original = address(), next = address();
        post("/auth/register", null, registration(original), 201);
        String old = login(original);
        String current = put("/api/profile", old, Map.of("fullName","Nora","email",next),200).get("token").asText();
        get("/api/profile", old, 401);
        get("/api/profile", current, 200);
        String password = "Nouveau-Atelier-2026";
        String path = "/api/profile/password";
        put(path, current, Map.of("oldPassword","erreur","newPassword",password,"confirmation",password),400);
        put(path, current, Map.of("oldPassword",PASSWORD,"newPassword",password,"confirmation","différente"),400);
        put(path, current, Map.of("oldPassword",PASSWORD,"newPassword",password,"confirmation",password),204);
        get("/api/profile", current, 401);
        post("/auth/login", null, Map.of("email",next,"password",password),200);
    }
}
