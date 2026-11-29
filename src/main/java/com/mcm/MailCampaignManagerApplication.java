package com.mcm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ==============================================================================
 * MailCampaignManagerApplication
 * ==============================================================================
 * Responsibility:
 * This is the bootstrap class and main entry point of the entire Spring Boot application.
 *
 * Laravel Equivalent:
 * In Laravel, every incoming HTTP request enters through public/index.php, which boots
 * the Laravel kernel ($app->make(...)->handle(...)). In Java Spring Boot, this class
 * contains the standard Java `public static void main(String[] args)` method that starts
 * the embedded Tomcat web server and initializes the Spring ApplicationContext.
 *
 * Annotations:
 * @SpringBootApplication: A meta-annotation that combines:
 *   1. @Configuration: Tags the class as a source of bean definitions for the application context.
 *   2. @EnableAutoConfiguration: Tells Spring Boot to start adding beans based on classpath settings.
 *   3. @ComponentScan: Tells Spring to scan the current package (`com.mcm`) and all sub-packages
 *      for Spring components (@Controller, @Service, @Repository, @Component).
 */
@SpringBootApplication
public class MailCampaignManagerApplication {

    public static void main(String[] args) {
        // Launches the Spring application, starts embedded Tomcat, and builds the dependency graph
        SpringApplication.run(MailCampaignManagerApplication.class, args);
    }
}
