# Spring MVC CRUD — Learning Guide

> **Goal:** Understand how to build a REST CRUD API using **Spring MVC 6** and **Java 21**
> *without* Spring Boot — so you can see exactly what Spring Boot auto-configures for you
> behind the scenes.

---

## Table of Contents

1. [What is CRUD?](#1-what-is-crud)
2. [Project Structure](#2-project-structure)
3. [The Layers (Architecture)](#3-the-layers-architecture)
4. [Key Spring Concepts](#4-key-spring-concepts)
   - [Inversion of Control (IoC) & Dependency Injection](#41-inversion-of-control-ioc--dependency-injection)
   - [The Application Context](#42-the-application-context)
   - [Beans](#43-beans)
   - [Spring MVC & DispatcherServlet](#44-spring-mvc--dispatcherservlet)
   - [REST and HTTP Methods](#45-rest-and-http-methods)
   - [Java Records (Java 16+)](#46-java-records-java-16)
5. [File-by-File Walkthrough](#5-file-by-file-walkthrough)
6. [What Spring Boot Would Have Done](#6-what-spring-boot-would-have-done)
7. [How to Run](#7-how-to-run)
8. [Try It With curl](#8-try-it-with-curl)
9. [Key Takeaways](#9-key-takeaways)

---

## 1. What is CRUD?

CRUD stands for the four fundamental operations of persistent storage:

| Letter | HTTP Method | Description              | Our Endpoint              |
|--------|-------------|--------------------------|---------------------------|
| **C**reate | `POST`  | Add a new resource       | `POST   /api/products`    |
| **R**ead   | `GET`   | Fetch one or many        | `GET    /api/products`    |
| **U**pdate | `PUT`   | Replace an existing one  | `PUT    /api/products/{id}` |
| **D**elete | `DELETE`| Remove a resource        | `DELETE /api/products/{id}` |

---

## 2. Project Structure

```
learn-spring-crud/
├── pom.xml                                      ← Maven build descriptor
├── CONCEPTS.md                                  ← This file
└── src/
    ├── main/
    │   └── java/com/krmayank/learn/
    │       ├── config/
    │       │   ├── WebAppInitializer.java        ← Replaces web.xml
    │       │   └── AppConfig.java               ← Spring MVC Java config
    │       ├── model/
    │       │   └── Product.java                 ← Domain model (Java record)
    │       ├── repository/
    │       │   ├── ProductRepository.java        ← Storage interface
    │       │   └── InMemoryProductRepository.java ← In-memory implementation
    │       ├── service/
    │       │   ├── ProductService.java           ← Business logic interface
    │       │   └── ProductServiceImpl.java       ← Business logic implementation
    │       └── controller/
    │           └── ProductController.java        ← HTTP layer
    └── test/
        └── java/com/krmayank/learn/controller/
            └── ProductControllerTest.java        ← Unit tests (no Spring context)
```

---

## 3. The Layers (Architecture)

This project follows a classic **3-layer architecture**:

```
HTTP Request
     │
     ▼
┌─────────────────────┐
│   Controller Layer  │  Receives HTTP, validates input, returns HTTP response
└────────┬────────────┘
         │ calls
         ▼
┌─────────────────────┐
│   Service Layer     │  Business logic, rules, transactions
└────────┬────────────┘
         │ calls
         ▼
┌─────────────────────┐
│  Repository Layer   │  Data access (database, in-memory, file, etc.)
└─────────────────────┘
```

**Why layers?**
- Each layer has one responsibility (Single Responsibility Principle).
- You can swap a layer's implementation without touching the others (e.g., replace
  `InMemoryProductRepository` with a JPA/Hibernate version, and the service layer
  never changes).

---

## 4. Key Spring Concepts

### 4.1 Inversion of Control (IoC) & Dependency Injection

**Traditional approach (you control):**
```java
ProductRepository repo = new InMemoryProductRepository();
ProductService    svc  = new ProductServiceImpl(repo);
ProductController ctrl = new ProductController(svc);
```

**IoC approach (framework controls):**
You *declare* what you need; Spring *creates and wires* it for you.

```java
// You just ask for a ProductService — Spring figures out how to build it
public ProductController(ProductService productService) {
    this.productService = productService;
}
```

**Why it matters:** Dependencies become explicit, easy to test, and easy to swap.

**Types of injection Spring supports:**

| Type | How | Recommendation |
|------|-----|----------------|
| Constructor injection | Via constructor parameter | ✅ Preferred |
| Setter injection | Via setter method | Acceptable for optional deps |
| Field injection (`@Autowired` on field) | Directly into field | ❌ Avoid — hides dependencies |

> This project uses **constructor injection throughout** — that is why the unit tests can
> run without Spring at all (they just `new` the objects manually).

---

### 4.2 The Application Context

The `ApplicationContext` is Spring's IoC container — a factory and registry for all beans.

When the app starts:
1. Spring scans classes annotated with `@Configuration`, `@Component`, `@Service`, etc.
2. It instantiates all `@Bean` methods.
3. It resolves constructor/setter dependencies automatically.
4. The container lives for the lifetime of the application.

---

### 4.3 Beans

A **bean** is any object managed by the Spring container.

You declare beans in two ways:

**Method 1 — `@Bean` in a `@Configuration` class (explicit, used in AppConfig.java):**
```java
@Bean
public ProductRepository productRepository() {
    return new InMemoryProductRepository();
}
```

**Method 2 — class-level stereotype annotations (component scan):**
```java
@Component   // generic
@Service     // service layer (semantic alias of @Component)
@Repository  // data layer (also enables exception translation)
@Controller  // MVC controller
@RestController // MVC controller + @ResponseBody
```

---

### 4.4 Spring MVC & DispatcherServlet

Spring MVC is built around the **Front Controller** pattern.

```
Browser/Client
      │
      │ HTTP request (e.g. GET /api/products/1)
      ▼
 ┌──────────────────────────────────────────┐
 │          DispatcherServlet               │
 │  (single entry point for all requests)  │
 └──────────┬───────────────────────────────┘
            │ consults HandlerMapping
            ▼
     ProductController.getById(1)
            │
            │ returns ResponseEntity<Product>
            ▼
     HttpMessageConverter (Jackson)
            │ serialises to JSON
            ▼
      HTTP 200 {"id":1,"name":"Laptop",...}
```

**Key annotations:**

| Annotation | Purpose |
|------------|---------|
| `@RestController` | Marks a class as a controller; every method return value is written to the HTTP response body (via Jackson) |
| `@RequestMapping("/api/products")` | Base URL for all methods in the class |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` | Map HTTP verbs to methods |
| `@PathVariable` | Binds a URL segment (`/api/products/{id}`) to a method parameter |
| `@RequestBody` | Deserialises the JSON request body into a Java object |

**Without Spring Boot** you must register the `DispatcherServlet` yourself.  
We do this in `WebAppInitializer` by extending
`AbstractAnnotationConfigDispatcherServletInitializer` — the Servlet container (Tomcat)
detects it automatically via the Java `ServiceLoader` mechanism.

---

### 4.5 REST and HTTP Methods

REST (REpresentational State Transfer) is an architectural style for designing web APIs.
The key ideas:

- Resources are identified by URLs (`/api/products`, `/api/products/1`).
- HTTP verbs express the *action* (`GET` = read, `POST` = create, etc.).
- The server is **stateless** — each request carries all the information needed.
- Responses use standard HTTP status codes to communicate outcome.

**Common status codes used in this app:**

| Code | Name | Meaning |
|------|------|---------|
| 200 | OK | Request succeeded, response body contains the result |
| 201 | Created | Resource was created successfully |
| 204 | No Content | Success, nothing to return (used for DELETE) |
| 404 | Not Found | The resource does not exist |

---

### 4.6 Java Records (Java 16+)

Java records are a concise way to create immutable data classes. The compiler generates
the constructor, getters, `equals`, `hashCode`, and `toString` automatically.

```java
// Traditional class (verbose)
public class Product {
    private final Long id;
    private final String name;
    // constructor, getters, equals, hashCode, toString... ~50 lines
}

// Record (concise — 1 line!)
public record Product(Long id, String name, String description, double price) {}
```

Jackson (Spring's default JSON library) can serialise/deserialise records with no extra
configuration.

---

## 5. File-by-File Walkthrough

### `WebAppInitializer.java`

Replaces `web.xml`. Extends `AbstractAnnotationConfigDispatcherServletInitializer`:
- `getServletConfigClasses()` → tells Spring which `@Configuration` class to use.
- `getServletMappings()` → maps `DispatcherServlet` to `"/"` (all URLs).

### `AppConfig.java`

The `@Configuration` class — equivalent to Spring's old `dispatcher-servlet.xml`.
- `@EnableWebMvc` → activates Spring MVC (registers Jackson, handler mappings, etc.).
- `@ComponentScan` → tells Spring where to look for `@RestController` classes.
- `@Bean` methods → register `ProductRepository` and `ProductService` as beans.

### `Product.java`

A Java 21 record used as both the **domain model** and **JSON DTO**.  
It has two helper methods (`of` and `withId`) to create modified copies cleanly.

### `ProductRepository.java` / `InMemoryProductRepository.java`

The interface defines *what* can be done; the implementation defines *how*.  
`ConcurrentHashMap` makes the store thread-safe; `AtomicLong` generates unique ids.

### `ProductService.java` / `ProductServiceImpl.java`

Thin service layer — the right place to add validation or business rules later.  
Uses constructor injection for testability.

### `ProductController.java`

The HTTP layer:
- `@RestController` + `@RequestMapping` set the base path.
- Each method handles one CRUD operation.
- `ResponseEntity<T>` gives full control over the HTTP status code and body.

### `ProductControllerTest.java`

Tests the full Controller → Service → Repository stack **without Spring**.  
Because everything uses constructor injection, `@BeforeEach` wires real instances.  
No mocking framework needed for this simple scenario.

---

## 6. What Spring Boot Would Have Done

| What we configured manually | What Spring Boot auto-configures |
|-----------------------------|----------------------------------|
| `WebAppInitializer` (servlet registration) | Embedded Tomcat starts automatically |
| `AppConfig` (`@EnableWebMvc`) | `spring-boot-starter-web` activates MVC |
| Jackson dependency in `pom.xml` | Included transitively via the starter |
| `maven-war-plugin` and WAR packaging | Executable JAR with embedded server |

Spring Boot is not magic — it is a large collection of `@ConditionalOn*` auto-configurations
that detect what is on your classpath and configure things accordingly. Building without it
first is a great way to understand what is really happening.

---

## 7. How to Run

### Prerequisites

- Java 21+
- Maven 3.9+
- A Servlet container — e.g. [Apache Tomcat 10.x](https://tomcat.apache.org/download-10.cgi)

### Build

```bash
mvn clean package
```

This produces `target/learn-spring-crud-1.0.0.war`.

### Deploy to Tomcat

Copy the WAR to Tomcat's `webapps/` directory:

```bash
cp target/learn-spring-crud-1.0.0.war $TOMCAT_HOME/webapps/ROOT.war
$TOMCAT_HOME/bin/startup.sh
```

The app will be available at `http://localhost:8080/api/products`.

### Run Tests

```bash
mvn test
```

---

## 8. Try It With curl

```bash
# Create a product
curl -s -X POST http://localhost:8080/api/products \
     -H "Content-Type: application/json" \
     -d '{"name":"Laptop","description":"16-inch","price":1299.99}' | jq

# List all products
curl -s http://localhost:8080/api/products | jq

# Get one product (replace 1 with the actual id)
curl -s http://localhost:8080/api/products/1 | jq

# Update a product
curl -s -X PUT http://localhost:8080/api/products/1 \
     -H "Content-Type: application/json" \
     -d '{"name":"Laptop Pro","description":"Updated","price":1499.99}' | jq

# Delete a product
curl -s -X DELETE http://localhost:8080/api/products/1 -v
```

---

## 9. Key Takeaways

| Concept | One-line summary |
|---------|-----------------|
| IoC / DI | Spring creates and wires your objects; you just declare what you need |
| Application Context | The IoC container — your bean factory and registry |
| `@Configuration` | A class that declares beans (replaces XML config) |
| `@EnableWebMvc` | Turns on the full Spring MVC stack |
| `DispatcherServlet` | The single front controller that routes all HTTP requests |
| `@RestController` | A controller whose methods return JSON directly |
| `ResponseEntity` | Gives you full control over HTTP status + body |
| Layered architecture | Controller → Service → Repository separates concerns |
| Java records | Concise, immutable value objects (Java 16+) |
| Constructor injection | Preferred DI style — explicit, testable, immutable |
