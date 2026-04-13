package com.secure.certmanagement.service;

import com.secure.certmanagement.dto.AuthResponseDto;
import com.secure.certmanagement.dto.UserLoginRequestDto;
import com.secure.certmanagement.dto.UserRegisterRequestDto;
import com.secure.certmanagement.entity.User;
import com.secure.certmanagement.exception.AuthenticationException;
import com.secure.certmanagement.exception.UserAlreadyExistsException;
import com.secure.certmanagement.repository.UserRepository;
import com.secure.certmanagement.security.JwtTokenProvider;
import com.secure.certmanagement.util.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for user authentication and authorization operations.
 * Handles user registration, login, and JWT token generation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new user in the system.
     */
    @Transactional
    public AuthResponseDto register(UserRegisterRequestDto request) {
        log.info("Registering new user with username: {}", request.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("User registration failed: username {} already taken", request.getUsername());
            throw new UserAlreadyExistsException(
                "Username '" + request.getUsername() + "' is already taken"
            );
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("User registration failed: email {} already in use", request.getEmail());
            throw new UserAlreadyExistsException(
                "Email '" + request.getEmail() + "' is already in use"
            );
        }

        // Create new user (default role is USER)
        User user = User.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .email(request.getEmail())
            .role(UserRole.USER)
            .active(true)
            .build();

        userRepository.save(user);
        log.info("User registered successfully with username: {}", request.getUsername());

        // Generate token for immediate login
        String token = jwtTokenProvider.generateToken(request.getUsername());

        return AuthResponseDto.builder()
            .token(token)
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getTokenExpirationInSeconds())
            .username(request.getUsername())
            .role(UserRole.USER.name())
            .build();
    }

    /**
     * Authenticate user and return JWT token.
     */
    @Transactional
    public AuthResponseDto login(UserLoginRequestDto request) {
        log.info("User login attempt with username: {}", request.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );

            User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthenticationException("User not found"));

            if (!user.isEnabled()) {
                log.warn("Login failed: user {} is inactive", request.getUsername());
                throw new AuthenticationException("User account is inactive");
            }

            String token = jwtTokenProvider.generateToken(request.getUsername());
            log.info("User {} logged in successfully", request.getUsername());

            return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getTokenExpirationInSeconds())
                .username(request.getUsername())
                .role(user.getRole().name())
                .build();

        } catch (org.springframework.security.core.AuthenticationException e) {
            log.warn("Authentication failed for user: {}", request.getUsername());
            throw new AuthenticationException("Invalid username or password");
        }
    }

    /**
     * Verify if JWT token is still valid.
     */
    public boolean verifyToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    /**
     * Get username from JWT token.
     */
    public String getUsernameFromToken(String token) {
        return jwtTokenProvider.getUsernameFromToken(token);
    }
}
