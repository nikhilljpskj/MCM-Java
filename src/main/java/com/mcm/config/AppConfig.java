package com.mcm.config;

import org.springframework.context.annotation.Configuration;

/**
 * ==============================================================================
 * AppConfig
 * ==============================================================================
 * Responsibility:
 * Acts as a central Spring configuration class for custom bean definitions.
 *
 * Laravel Equivalent:
 * In Laravel, this plays the role of an AppServiceProvider.php (registering
 * singletons, third-party clients, custom helpers).
 *
 * Annotations:
 * @Configuration: Informs the Spring IoC (Inversion of Control) container that this class
 * contains @Bean factory methods that will be instantiated, configured, and managed
 * as Spring Beans.
 */
@Configuration
public class AppConfig {
    // Custom beans (e.g., custom formatters, ThreadPoolTaskExecutors) will be registered here.
}
