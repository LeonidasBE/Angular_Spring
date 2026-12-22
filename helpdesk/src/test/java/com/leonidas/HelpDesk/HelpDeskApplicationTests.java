package com.leonidas.HelpDesk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leonidas.HelpDesk.api.entity.ChangeStatus;
import com.leonidas.HelpDesk.api.entity.Ticket;
import com.leonidas.HelpDesk.api.entity.User;
import com.leonidas.HelpDesk.api.enums.ProfileEnum;
import com.leonidas.HelpDesk.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HelpDeskApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @Test
    void contextLoads() {
        assertThat(users.findByEmail("admin@helpdesk.com")).isNull();
    }

    @Test
    void loginAndRefresh() throws Exception {
        User user = new User();
        user.setEmail("test@example.org");
        user.setProfile(ProfileEnum.ROLE_ADMIN);
        user.setPassword(encoder.encode("test-only"));
        users.insert(user);
        String body = json.writeValueAsString(Map.of("email", user.getEmail(), "password", "test-only"));
        mvc.perform(writeRequest("/api/auth").contentType("application/json").content(body.replace("test-only", "incorrect")))
                .andExpect(status().isUnauthorized());
        String response = mvc.perform(writeRequest("/api/auth").contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.user.password").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(response).required("token").asText();
        for (String header : List.of(token, "Bearer " + token)) {
            String renewed = mvc.perform(writeRequest("/api/refresh").header("Authorization", header))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.user.password").doesNotHaveJsonPath())
                    .andReturn().getResponse().getContentAsString();
            String next = json.readTree(renewed).required("token").asText();
            assertThat(next).isNotEqualTo(token);
            mvc.perform(get("/api/user/" + user.getId()).header("Authorization", next))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.password").doesNotHaveJsonPath());
        }
    }

    @Test
    void rejectsMissingAndInvalidTokens() throws Exception {
        mvc.perform(writeRequest("/api/refresh")).andExpect(status().isUnauthorized());
        mvc.perform(writeRequest("/api/refresh").header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder writeRequest(String path) throws Exception {
        var cookie = mvc.perform(get("/api/csrf")).andExpect(status().isNoContent())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(cookie).isNotNull();
        return post(path).cookie(cookie).header("X-XSRF-TOKEN", cookie.getValue());
    }

    @Test
    void rejectsMissingOrMismatchedCsrf() throws Exception {
        mvc.perform(post("/api/auth")).andExpect(status().isForbidden());
        var cookie = mvc.perform(get("/api/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/refresh").cookie(cookie).header("X-XSRF-TOKEN", "wrong"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cors() throws Exception {
        String origin = "http://localhost:4200";
        mvc.perform(options("/api/auth").header("Origin", origin).header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", origin));
        mvc.perform(options("/api/auth").header("Origin", "https://other.example")
                .header("Access-Control-Request-Method", "POST")).andExpect(status().isForbidden());
    }

    @Test
    void ticketAndHistoryHidePasswords() throws Exception {
        User user = new User();
        user.setPassword("private-hash");
        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setAssignedUser(user);
        ChangeStatus change = new ChangeStatus();
        change.setUserChange(user);
        ticket.setChanges(List.of(change));
        assertThat(json.writeValueAsString(ticket)).doesNotContain("password", "private-hash");
    }
}
