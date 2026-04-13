package com.secure.certmanagement.controller;

import com.secure.certmanagement.CertificateManagementApplication;
import com.secure.certmanagement.dto.AuthResponseDto;
import com.secure.certmanagement.dto.UserLoginRequestDto;
import com.secure.certmanagement.dto.UserRegisterRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController.
 */
@SpringBootTest(classes = CertificateManagementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private UserRegisterRequestDto registerRequest;
    private UserLoginRequestDto loginRequest;

    @BeforeEach
    void setUp() {
        registerRequest = UserRegisterRequestDto.builder()
            .username("testuser")
            .password("TestPassword123!")
            .email("test@example.com")
            .build();

        loginRequest = UserLoginRequestDto.builder()
            .username("testuser")
            .password("TestPassword123!")
            .build();
    }

    @Test
    @DisplayName("Should successfully register user")
    void testRegisterUser_Success() throws Exception {
        mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.token").isNotEmpty())
            .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("Should fail registration with invalid request")
    void testRegisterUser_InvalidRequest() throws Exception {
        UserRegisterRequestDto invalidRequest = UserRegisterRequestDto.builder()
            .username("ab")
            .password("short")
            .email("invalid-email")
            .build();

        mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should successfully login user")
    void testLoginUser_Success() throws Exception {
        // First register user
        mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)));

        // Then login
        mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.token").isNotEmpty())
            .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("Should fail login with invalid credentials")
    void testLoginUser_InvalidCredentials() throws Exception {
        // Register user first
        mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)));

        // Try to login with wrong password
        UserLoginRequestDto wrongPassword = UserLoginRequestDto.builder()
            .username("testuser")
            .password("WrongPassword123!")
            .build();

        mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(wrongPassword)))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should fail registration with duplicate username")
    void testRegisterUser_DuplicateUsername() throws Exception {
        // Register first user
        mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)));

        // Try to register with same username
        mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.success").value(false));
    }
}
