package com.mcm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ==============================================================================
 * SystemStatusResponse (DTO - Data Transfer Object)
 * ==============================================================================
 * Responsibility:
 * Represents the structured JSON payload returned by the system status / health check API.
 *
 * Laravel Equivalent:
 * In Laravel, controllers often return associative arrays:
 *   return response()->json(['status' => 'UP', 'app' => 'MCM']);
 * Or use JsonResource (e.g. SystemStatusResource).
 * In Java, because of static typing, we define strongly-typed classes (DTOs) with clear fields.
 * Spring uses Jackson ObjectMapper under the hood to automatically serialize this Java object
 * into JSON.
 *
 * Lombok Annotations:
 * @Data: Generates getters, setters, toString(), equals(), and hashCode() methods automatically.
 * @Builder: Implements the Builder design pattern for fluid object instantiation.
 * @NoArgsConstructor: Generates a no-argument constructor (required by JSON deserializers like Jackson).
 * @AllArgsConstructor: Generates a constructor with all arguments.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatusResponse {

    private String status;
    private String applicationName;
    private String version;
    private String environment;
    private String javaVersion;
    private String jvmVendor;
    private LocalDateTime serverTime;
    private long uptimeMillis;
    private String message;
}
