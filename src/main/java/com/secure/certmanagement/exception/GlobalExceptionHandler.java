package com.secure.certmanagement.exception;

import com.secure.certmanagement.dto.ApiResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 * Handles all exceptions and returns standardized error responses.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handle certificate not found exception.
     */
    @ExceptionHandler(CertificateNotFoundException.class)
    public ResponseEntity<ApiResponseDto<?>> handleCertificateNotFoundException(
            CertificateNotFoundException ex, WebRequest request) {
        log.warn("Certificate not found: {}", ex.getMessage());
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.NOT_FOUND.value())
            .success(false)
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle certificate operation exception.
     */
    @ExceptionHandler(CertificateOperationException.class)
    public ResponseEntity<ApiResponseDto<?>> handleCertificateOperationException(
            CertificateOperationException ex, WebRequest request) {
        log.error("Certificate operation failed: {}", ex.getMessage(), ex);
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .success(false)
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle user not found exception.
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponseDto<?>> handleUserNotFoundException(
            UserNotFoundException ex, WebRequest request) {
        log.warn("User not found: {}", ex.getMessage());
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.NOT_FOUND.value())
            .success(false)
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle user already exists exception.
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiResponseDto<?>> handleUserAlreadyExistsException(
            UserAlreadyExistsException ex, WebRequest request) {
        log.warn("User registration failed: {}", ex.getMessage());
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.CONFLICT.value())
            .success(false)
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * Handle authentication exception.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponseDto<?>> handleAuthenticationException(
            AuthenticationException ex, WebRequest request) {
        log.warn("Authentication failed: {}", ex.getMessage());
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.UNAUTHORIZED.value())
            .success(false)
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle access denied exception.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDto<?>> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        log.warn("Access denied: {}", ex.getMessage());
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.FORBIDDEN.value())
            .success(false)
            .message("Access denied: insufficient permissions")
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * Handle method argument not valid exception.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDto<?>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex, WebRequest request) {
        log.warn("Validation failed: {}", ex.getMessage());
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .success(false)
            .message("Validation failed")
            .errors(errors)
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle general exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<?>> handleGlobalException(
            Exception ex, WebRequest request) {
        log.error("Unexpected error occurred", ex);
        
        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .success(false)
            .message("An unexpected error occurred. Please try again later.")
            .timestamp(LocalDateTime.now())
            .build();
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
