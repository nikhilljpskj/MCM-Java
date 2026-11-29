package com.mcm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * ==============================================================================
 * ApiErrorResponse (Standardized Error Envelope)
 * ==============================================================================
 * Responsibility:
 * Guarantees a consistent, professional JSON error structure across all HTTP errors.
 *
 * Laravel Equivalent:
 * In Laravel, failed validation returns:
 *   { "message": "The name field is required.", "errors": { "name": [...] } }
 * This class achieves the identical standardized structure in Spring Boot.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponse {

    private int statusCode;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private Map<String, String> fieldErrors;
}
