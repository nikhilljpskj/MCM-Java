package com.mcm.controller;

import com.mcm.dto.SystemStatusResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;

/**
 * ==============================================================================
 * SystemStatusController (REST Controller)
 * ==============================================================================
 * Responsibility:
 * Provides a lightweight health check and status REST API endpoint (/api/v1/status)
 * to verify that the Spring Boot container, web server, and Jackson JSON serialization
 * are fully operational.
 *
 * Laravel Equivalent:
 * Analogous to a Laravel controller route:
 *   Route::get('/api/v1/status', [SystemStatusController::class, 'getStatus']);
 *
 * Annotations:
 * @RestController: Combines @Controller and @ResponseBody. Tells Spring that every method
 *   returns domain objects directly serialized to JSON (not HTML views).
 * @RequestMapping("/api/v1/status"): Sets the base URL path prefix for all endpoints in this class.
 * @GetMapping: Maps HTTP GET requests to this handler method (equivalent to Route::get()).
 * @Value("${...}"): Injects values from application.yml (equivalent to Laravel's config('app.name')).
 */
@RestController
@RequestMapping("/api/v1/status")
public class SystemStatusController {

    private final String appName;
    private final String appVersion;
    private final String appEnvironment;

    /**
     * Constructor-Based Dependency Injection:
     * In enterprise Spring Boot, constructor injection is the industry gold standard.
     * It ensures immutable fields (final) and allows easy mock injection in unit tests
     * without needing reflection.
     */
    public SystemStatusController(
            @Value("${app.name:Mail Campaign Manager (MCM)}") String appName,
            @Value("${app.version:1.0.0-SNAPSHOT}") String appVersion,
            @Value("${app.environment:development}") String appEnvironment) {
        this.appName = appName;
        this.appVersion = appVersion;
        this.appEnvironment = appEnvironment;
    }

    @GetMapping
    public ResponseEntity<SystemStatusResponse> getSystemStatus() {
        // Collect JVM runtime information
        long uptime = ManagementFactory.getRuntimeMXBean().getUptime();
        String javaVersion = System.getProperty("java.version");
        String jvmVendor = System.getProperty("java.vendor");

        // Construct strongly-typed DTO using Lombok's Builder pattern
        SystemStatusResponse status = SystemStatusResponse.builder()
                .status("UP")
                .applicationName(appName)
                .version(appVersion)
                .environment(appEnvironment)
                .javaVersion(javaVersion)
                .jvmVendor(jvmVendor)
                .serverTime(LocalDateTime.now())
                .uptimeMillis(uptime)
                .message("Phase 1: Java fundamentals and Maven project setup completed successfully.")
                .build();

        return ResponseEntity.ok(status);
    }
}
