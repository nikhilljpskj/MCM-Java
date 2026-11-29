# Java & Spring Boot Interview Preparation Guide (MCM Edition)

This master document is maintained throughout the development of the **Mail Campaign Manager (MCM)**. It provides interview answers, practical architecture examples from our code, and direct comparisons with PHP/Laravel.

---

## 1. Core Java & The Java Virtual Machine (JVM)

### Beginner Explanation
Java is a statically typed, compiled, object-oriented language. Unlike PHP, which is interpreted script-by-script during each HTTP request by PHP-FPM, Java source code (`.java`) is compiled by `javac` into platform-independent **Bytecode** (`.class` files). The **Java Virtual Machine (JVM)** executes this bytecode on any OS (Write Once, Run Anywhere).

### Practical Example from MCM
In MCM, `MailCampaignManagerApplication.java` is compiled by Maven into `target/classes/com/mcm/MailCampaignManagerApplication.class`. When launched, the JVM loads this class into memory, starts the embedded Tomcat server on a persistent process, and listens for requests on port 8080 without re-parsing code on every HTTP hit.

### Intermediate Explanation: JVM Memory Model
The JVM memory is divided into:
1. **Heap Memory:** Where all objects and arrays reside (e.g. `SystemStatusResponse` instances, Spring Beans). Managed by the **Garbage Collector (GC)**.
   - *Young Generation (Eden + Survivor Spaces S0/S1):* Short-lived objects (e.g. DTOs created per request).
   - *Old (Tenured) Generation:* Long-lived objects (e.g. Spring singletons, DB connection pools).
2. **Stack Memory:** Per-thread execution memory. Stores primitive local variables and references to heap objects. Cleared automatically when method execution returns.
3. **Metaspace (Native Memory):** Stores loaded class metadata, bytecodes, static variables, and method signatures.
4. **Program Counter (PC) Register & Native Method Stack:** Tracks bytecode instruction addresses.

---

## 2. Spring MVC Architecture & Request Dispatching

### Beginner Explanation
Spring MVC uses the **Front Controller** architectural pattern. A single central servlet called `DispatcherServlet` intercepts all incoming HTTP requests and delegates them to specific controller methods.

### Request Flow in Spring Boot
1. Client sends `POST /api/v1/campaigns` with a JSON payload.
2. Embedded Tomcat receives the socket connection and routes the request to `DispatcherServlet`.
3. `DispatcherServlet` consults `HandlerMapping` to locate `CampaignController.createCampaign()`.
4. `HandlerAdapter` invokes the method, using `HttpMessageConverter` (Jackson) to deserialize JSON into `CreateCampaignRequest`.
5. Spring calls Jakarta Bean Validation (`@Valid`) to check constraints (`@NotBlank`, `@Size`, `@Min`).
6. The controller delegates to `CampaignService` and returns a `ResponseEntity<CampaignResponse>`.
7. `DispatcherServlet` converts the response to JSON and writes it to the HTTP response stream.

---

## 3. Data Transfer Objects (DTOs) vs. Entities

### Why should we never expose database entities directly in REST controllers?
1. **Security & Mass Assignment (Over-Posting):** Exposing entities allows malicious users to send fields like `id`, `role`, or `is_admin`, which could overwrite protected database columns.
2. **Decoupling:** Database schemas evolve for indexing, normalization, and relational efficiency, while public REST API contracts must remain stable for backward compatibility.
3. **Lazy Loading & Circular Serialization:** JPA entity relationships (`@OneToMany`, `@ManyToOne`) can cause infinite loops during Jackson JSON serialization (`StackOverflowError`) or trigger N+1 queries.
4. **Validation Separation:** Request DTOs carry HTTP validation rules (`@NotBlank`), whereas entity annotations enforce database constraints (`@Column(nullable = false)`).

---

## 4. Multi-Threading & Concurrency: `ConcurrentHashMap` & `AtomicLong`

### Practical Example from MCM Phase 2
In `InMemoryCampaignServiceImpl`, we manage state using `ConcurrentHashMap<Long, CampaignResponse>` and `AtomicLong idSequence`:

#### Q: Why not use a standard `HashMap` or `long id = 1000`?
**Answer:**
- **`HashMap` is not thread-safe.** If two concurrent HTTP requests call `createCampaign()` simultaneously, a standard `HashMap` can suffer from race conditions, data loss, or internal corruption during hash bucket resizing.
- **`ConcurrentHashMap`** divides the hash table into segments or uses bucket-level synchronized locks with lock-free volatile reads, allowing high-throughput concurrent access across Tomcat threads without blocking.
- **`long id++` is not atomic.** In Java, `id++` consists of 3 distinct bytecode operations: read, increment, and write. Under high concurrency, two threads can read the same value, resulting in duplicate campaign IDs. **`AtomicLong.incrementAndGet()`** uses hardware-level CAS (Compare-And-Swap) CPU instructions to atomically increment the value without locks.

---

## 5. Global Exception Handling (`@RestControllerAdvice`)

### Laravel Comparison
In Laravel, uncaught exceptions are rendered in `app/Exceptions/Handler.php`. In Spring Boot, `@RestControllerAdvice` provides a centralized component to intercept exceptions thrown anywhere in the controller layer:
- `@ExceptionHandler(ResourceNotFoundException.class)` translates domain lookup failures into clean `404 Not Found` JSON envelopes.
- `@ExceptionHandler(MethodArgumentNotValidException.class)` intercepts `@Valid` bean validation failures and extracts field-level error messages into a structured `400 Bad Request` dictionary.
