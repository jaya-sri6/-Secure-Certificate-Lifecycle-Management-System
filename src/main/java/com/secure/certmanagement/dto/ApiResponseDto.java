package com.secure.certmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for generic API responses.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Generic API response wrapper")
public class ApiResponseDto<T> {

    @Schema(description = "HTTP status code", example = "200")
    private int status;

    @Schema(description = "Success flag", example = "true")
    private boolean success;

    @Schema(description = "Response message", example = "Operation completed successfully")
    private String message;

    @Schema(description = "Response data")
    private T data;

    @Schema(description = "Error details if applicable")
    private Object errors;

    @Schema(description = "Response timestamp", example = "2024-01-01T10:00:00")
    private LocalDateTime timestamp;
}
