package com.example.userapi.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Boots the full application context (real SecurityConfig, JWT filter and method security)
 * to prove that production authorization is actually enforced — unlike the controller
 * slice tests, this does not exclude security or disable filters.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void protectedEndpoints_enforceJwtAndRoles() throws Exception {
        String body = objectMapper.writeValueAsString(new RegisterPayload(
                "Ada", "Lovelace", "ada-security@example.com", "password123"
        ));

        MvcResult registered = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(registered.getResponse().getContentAsString());
        String token = json.get("accessToken").asText();
        long ownId = json.get("user").get("id").asLong();

        // No token -> 401 Unauthorized
        mockMvc.perform(get("/users"))
                .andExpect(status().isUnauthorized());

        // USER token on an ADMIN-only endpoint -> 403 Forbidden
        mockMvc.perform(get("/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        // USER token reading their own record -> 200 OK (owner rule)
        mockMvc.perform(get("/users/" + ownId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // AI endpoint requires authentication -> 401 without a token
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content("{\"prompt\":\"hello\"}"))
                .andExpect(status().isUnauthorized());
    }

    private record RegisterPayload(String firstName, String lastName, String email, String password) {
    }
}
