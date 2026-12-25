package tn.eniso.computehive.modules.users.ws.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.eniso.computehive.modules.users.service.api.UsersModule;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = SecurityConfigurationTest.TestApplication.class)
@AutoConfigureMockMvc
@Import({SecurityConfigurationTest.ProbeController.class, SecurityConfiguration.class,
        SessionAuthenticationFilter.class})
class SecurityConfigurationTest {

    @Autowired MockMvc mvc;
    @MockBean UsersModule users;

    /** Ce module n'a pas d'application : le test fournit sa propre configuration Spring Boot. */
    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication { }

    @RestController
    static class ProbeController {
        @GetMapping("/api/dashboard") String dashboard() { return "global"; }
        @GetMapping("/api/dashboard/me") String myDashboard() { return "mine"; }
        @GetMapping("/api/jobs") String jobs() { return "jobs"; }
        @PostMapping("/api/jobs") String submit() { return "submitted"; }
        @GetMapping("/api/machines") String machines() { return "machines"; }
        @GetMapping("/api/quotas") String ranking() { return "ranking"; }
        @GetMapping("/api/quotas/me") String myQuota() { return "my quota"; }
        @GetMapping("/api/quotas/{userId}") String quota() { return "quota"; }
        @GetMapping("/api/admin/users") String users() { return "users"; }
        @GetMapping("/api/auth/csrf") String csrf(CsrfToken token) { return token.getToken(); }
        @PostMapping("/api/auth/signup") String signup() { return "signup"; }
    }

    @Test
    void anonymousUsersCannotAccessPrivateApi() throws Exception {
        mvc.perform(get("/api/jobs")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "member-1", roles = "MEMBER")
    void memberCanAccessPersonalViewsButNotGlobalOrAdminData() throws Exception {
        mvc.perform(get("/api/jobs")).andExpect(status().isOk());
        mvc.perform(get("/api/dashboard/me")).andExpect(status().isOk());
        mvc.perform(get("/api/quotas/me")).andExpect(status().isOk());
        mvc.perform(get("/api/dashboard")).andExpect(status().isForbidden());
        mvc.perform(get("/api/machines")).andExpect(status().isForbidden());
        mvc.perform(get("/api/quotas")).andExpect(status().isForbidden());
        mvc.perform(get("/api/quotas/member-2")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin-1", roles = "ADMIN")
    void adminCanAccessGlobalViews() throws Exception {
        mvc.perform(get("/api/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/api/machines")).andExpect(status().isOk());
        mvc.perform(get("/api/quotas")).andExpect(status().isOk());
        mvc.perform(get("/api/quotas/member-2")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/users")).andExpect(status().isOk());
        mvc.perform(get("/api/dashboard/me")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "member-1", roles = "MEMBER")
    void csrfProtectsStateChangingRequests() throws Exception {
        mvc.perform(post("/api/jobs").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        Cookie csrfCookie = fetchCsrfCookie();
        mvc.perform(post("/api/jobs").cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
    }

    @Test
    void signupRemainsPublic() throws Exception {
        Cookie csrfCookie = fetchCsrfCookie();
        mvc.perform(post("/api/auth/signup").cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
    }

    private Cookie fetchCsrfCookie() throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        if (cookie == null) {
            throw new AssertionError("CSRF cookie was not issued");
        }
        return cookie;
    }
}
