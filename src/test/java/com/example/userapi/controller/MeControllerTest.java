package com.example.userapi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.userapi.domain.Role;
import com.example.userapi.dto.ChangePasswordRequest;
import com.example.userapi.dto.UpdateProfileRequest;
import com.example.userapi.dto.UserResponse;
import com.example.userapi.exception.GlobalExceptionHandler;
import com.example.userapi.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(controllers = MeController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class MeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void getProfile_returnsOk() throws Exception {
        when(userService.getProfile("ada@example.com")).thenReturn(sampleUser());

        mockMvc.perform(get("/api/v1/me").with(authenticatedAs("ada@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void updateProfile_returnsOk() throws Exception {
        when(userService.updateProfile(eq("ada@example.com"), any(UpdateProfileRequest.class)))
                .thenReturn(sampleUser());

        mockMvc.perform(patch("/api/v1/me")
                        .with(authenticatedAs("ada@example.com"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(Objects.requireNonNull(objectMapper.writeValueAsString(
                                new UpdateProfileRequest("Ada", "Lovelace", "ada@example.com")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ada"));
    }

    @Test
    void changePassword_returnsNoContent() throws Exception {
        mockMvc.perform(put("/api/v1/me/password")
                        .with(authenticatedAs("ada@example.com"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(Objects.requireNonNull(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("password123", "newpassword123")
                        ))))
                .andExpect(status().isNoContent());

        verify(userService).changePassword(eq("ada@example.com"), any(ChangePasswordRequest.class));
    }

    private UserResponse sampleUser() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        return new UserResponse(1L, "Ada", "Lovelace", "ada@example.com", Role.USER, now);
    }

    private RequestPostProcessor authenticatedAs(String email) {
        return request -> {
            request.setUserPrincipal(new UsernamePasswordAuthenticationToken(
                    email,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_USER"))
            ));
            return request;
        };
    }
}
