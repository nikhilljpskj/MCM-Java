# MCM System Architecture & High-Level Design

## 1. Enterprise Layered Architecture

MCM adheres to standard Spring Enterprise 3-Tier Layered Architecture:

```
[ Client / Browser / Postman ]
               │
               ▼  (HTTP / JSON / Thymeleaf)
┌──────────────────────────────────────────────┐
│  Presentation Layer: REST Controllers        │
│  com.mcm.controller.*                        │
│  - Accepts HTTP requests                     │
│  - Validates DTOs (@Valid)                   │
│  - Delegates to Service layer                │
│  - Returns ResponseEntity<DTO>               │
└──────────────────────┬───────────────────────┘
                       │
                       ▼  (DTOs)
┌──────────────────────────────────────────────┐
│  Business Layer: Services                    │
│  com.mcm.service.*                           │
│  - Orchestrates business rules               │
│  - Manages Transactions (@Transactional)     │
│  - Interacts with Queues, Parsers, Mailer    │
└──────────────┬───────────────────────┬───────┘
               │                       │
               ▼                       ▼
┌──────────────────────────────┐  ┌──────────────────────────────┐
│ Data Access Layer            │  │ Asynchronous Queue & Workers │
│ com.mcm.repository.*         │  │ com.mcm.queue.*              │
│ com.mcm.entity.*             │  │ com.mcm.worker.*             │
│ - Spring Data JPA Interfaces │  │ - Redis Producer & Consumer  │
│ - Hibernate ORM Mappings     │  │ - Batching & Worker Recovery │
│ - Oracle Database            │  │ - Mail Dispatch Engine       │
└──────────────────────────────┘  └──────────────────────────────┘
```

## 2. Laravel vs. Spring Boot Architectural Comparison

| Architecture Concept | PHP / Laravel | Java / Spring Boot |
| :--- | :--- | :--- |
| **Execution Model** | Shared-nothing, process-per-request (PHP-FPM) | Persistent JVM, multi-threaded in-memory container (Tomcat) |
| **Dependency Injection** | Service Container (`app()->make()`) | Spring IoC Container (`ApplicationContext`) with `@Autowired` or Constructor Injection |
| **Routing & Controllers** | `routes/web.php` + `routes/api.php` | `@RestController` + `@RequestMapping` annotations |
| **Data Transfer** | Array or FormRequest / JsonResource | Strongly-typed DTO classes + Jackson JSON Serializer |
| **Database ORM** | Eloquent (Active Record pattern) | Spring Data JPA + Hibernate (Data Mapper pattern) |
| **Configuration** | `.env` + `config/*.php` | `application.yml` + `@Value` / `@ConfigurationProperties` |
| **Scheduled Tasks** | `php artisan schedule:run` via Cron | `@EnableScheduling` + `@Scheduled` inside JVM threads |
| **Queue / Background Jobs**| Laravel Horizon / Redis Queue | Redis Streams / Pub-Sub + Spring `@Async` / Workers |
| **Package Management** | Composer (`composer.json`) | Maven (`pom.xml`) |
| **Testing** | PHPUnit / Pest | JUnit 5 + Mockito + AssertJ |
