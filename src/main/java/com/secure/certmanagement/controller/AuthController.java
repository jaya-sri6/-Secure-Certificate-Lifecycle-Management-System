package com.secure.certmanagement.controller;

import com.secure.certmanagement.dto.*;
import com.secure.certmanagement.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * Controller for authentication endpoints.
 * Handles user registration, login, and token validation.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication and authorization endpoints")
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user.
     */
    @PostMapping("/register")
    @Operation(
        summary = "Register new user",
        description = "Create a new user account and receive JWT token"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User registered successfully",
            content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "409", description = "User already exists")
    })
    public ResponseEntity<ApiResponseDto<?>> register(@Valid @RequestBody UserRegisterRequestDto request) {
        log.info("Registration request for user: {}", request.getUsername());

        AuthResponseDto authResponse = authService.register(request);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.CREATED.value())
            .success(true)
            .message("User registered successfully")
            .data(authResponse)
            .timestamp(LocalDateTime.now())
            .build();

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Login user and return JWT token.
     */
    @PostMapping("/login")
    @Operation(
        summary = "Login user",
        description = "Authenticate user and return JWT token"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login successful",
            content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<ApiResponseDto<?>> login(@Valid @RequestBody UserLoginRequestDto request) {
        log.info("Login request for user: {}", request.getUsername());

        AuthResponseDto authResponse = authService.login(request);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Login successful")
            .data(authResponse)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Verify JWT token validity.
     */
    @PostMapping("/verify")
    @Operation(
        summary = "Verify token",
        description = "Check if JWT token is still valid"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token verification result"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDto<?>> verifyToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        boolean isValid = authService.verifyToken(token);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(isValid)
            .message(isValid ? "Token is valid" : "Token is invalid or expired")
            .data(isValid)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }
}
