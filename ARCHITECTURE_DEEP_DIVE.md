# 📖 BookEVCharge — Complete Architecture & Code Deep-Dive

> This document explains **every layer** of the BookEVCharge application from a developer's perspective, covering Spring Boot concepts, design patterns, and how data flows from an HTTP request all the way to the database and back.

---

## Table of Contents

1. [High-Level Architecture](#1-high-level-architecture)
2. [Project Structure & Build (pom.xml)](#2-project-structure--build-pomxml)
3. [Application Entry Point](#3-application-entry-point)
4. [Configuration (application.properties)](#4-configuration-applicationproperties)
5. [Entity Layer (JPA / Hibernate)](#5-entity-layer-jpa--hibernate)
6. [Repository Layer (Spring Data JPA)](#6-repository-layer-spring-data-jpa)
7. [Service Layer (Business Logic)](#7-service-layer-business-logic)
8. [Controller Layer (REST APIs)](#8-controller-layer-rest-apis)
9. [DTO Layer (Data Transfer Objects)](#9-dto-layer-data-transfer-objects)
10. [Security Layer (Spring Security + JWT)](#10-security-layer-spring-security--jwt)
11. [Exception Handling](#11-exception-handling)
12. [Utility Layer](#12-utility-layer)
13. [Request Lifecycle — End-to-End Flow](#13-request-lifecycle--end-to-end-flow)
14. [Key Concepts Explained](#14-key-concepts-explained)
15. [Database Schema (ER Diagram)](#15-database-schema-er-diagram)
16. [API Endpoint Summary](#16-api-endpoint-summary)
17. [Enhancements Applied](#17-enhancements-applied)

---

## 1. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        CLIENT (Browser / Mobile App)                     │
└─────────────────────────────┬───────────────────────────────────────────┘
                              │ HTTP Request (JSON + JWT Bearer Token)
                              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                     Spring Boot Embedded Tomcat (:8080)                  │
│ ┌──────────────────────────────────────────────────────────────────┐    │
│ │               SECURITY FILTER CHAIN (Spring Security)            │    │
│ │  ┌────────────────────────────────────────────────────────────┐  │    │
│ │  │  JwtAuthenticationFilter (OncePerRequestFilter)            │  │    │
│ │  │  • Extracts JWT from Authorization header                  │  │    │
│ │  │  • Validates token via JwtTokenProvider                    │  │    │
│ │  │  • Loads UserDetails from CustomUserDetailsService         │  │    │
│ │  │  • Sets SecurityContext Authentication                     │  │    │
│ │  └────────────────────────────────────────────────────────────┘  │    │
│ └──────────────────────────────────────────────────────────────────┘    │
│                              │                                          │
│                              ▼                                          │
│ ┌──────────────────────────────────────────────────────────────────┐    │
│ │              REST CONTROLLERS (@RestController)                   │    │
│ │  • AuthenticationController  — /auth/**                          │    │
│ │  • UserController           — /users/**                          │    │
│ │  • StationController        — /stations/**                       │    │
│ └──────────────────────────────────────────────────────────────────┘    │
│                              │                                          │
│                              ▼                                          │
│ ┌──────────────────────────────────────────────────────────────────┐    │
│ │                  SERVICE LAYER (@Service)                         │    │
│ │  • UserService                                                   │    │
│ │  • StationService                                                │    │
│ │  • CustomUserDetailsService                                      │    │
│ └──────────────────────────────────────────────────────────────────┘    │
│                              │                                          │
│                              ▼                                          │
│ ┌──────────────────────────────────────────────────────────────────┐    │
│ │              REPOSITORY LAYER (Spring Data JPA)                   │    │
│ │  • UserRepository, StationRepository, BookingRepository          │    │
│ │  • PaymentRepository, ReviewRepository, ChargingSlotRepository   │    │
│ │  • ConnectorRepository, TimeSlotRepository, etc.                 │    │
│ └──────────────────────────────────────────────────────────────────┘    │
│                              │                                          │
│                              ▼                                          │
│ ┌──────────────────────────────────────────────────────────────────┐    │
│ │                    DATABASE (H2 / PostgreSQL)                     │    │
│ │  Tables: users, stations, charging_slots, time_slots,            │    │
│ │          bookings, payments, reviews, connectors,                 │    │
│ │          amenities, facilities                                    │    │
│ └──────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Project Structure & Build (pom.xml)

### What is Maven / pom.xml?
Maven is a build automation tool. The `pom.xml` is the Project Object Model — it declares:
- **Parent**: `spring-boot-starter-parent:3.4.1` — provides dependency management so you don't have to specify versions for every Spring library.
- **Properties**: Java 17, JJWT 0.12.6, PostgreSQL 42.7.11, Springdoc 2.2.0.
- **Dependencies** (what libraries the project uses).

### Key Dependencies Explained

| Dependency | Purpose |
|---|---|
| `spring-boot-starter-web` | Embedded Tomcat + Spring MVC for REST APIs |
| `spring-boot-starter-security` | Spring Security framework (authentication/authorization) |
| `spring-boot-starter-data-jpa` | JPA + Hibernate ORM for database access |
| `spring-boot-starter-validation` | Jakarta Bean Validation (`@NotBlank`, `@Email`, etc.) |
| `spring-boot-starter-mail` | Email sending capability |
| `spring-boot-starter-actuator` | Health checks, metrics endpoints (`/actuator/health`) |
| `h2` | Lightweight in-memory database for development |
| `postgresql` | Production-grade RDBMS driver |
| `jjwt-api/impl/jackson` | JSON Web Token creation and validation |
| `lombok` | Reduces boilerplate (`@Data`, `@Builder`, `@Slf4j`) |
| `springdoc-openapi-starter-webmvc-ui` | Swagger UI auto-generated API docs |

### Build Plugins

| Plugin | Purpose |
|---|---|
| `maven-compiler-plugin` | Compiles Java 17 source; registers Lombok annotation processor |
| `spring-boot-maven-plugin` | Creates executable JAR/WAR; excludes Lombok from production artifact |

---

## 3. Application Entry Point

**File**: `BookevchargeApplication.java`

```java
@SpringBootApplication
@ComponentScan(basePackages = "com.project.bookevcharge")
@EnableJpaRepositories(basePackages = "com.project.bookevcharge.Repository")
@EnableScheduling
public class BookevchargeApplication { ... }
```

### Annotations Explained

| Annotation | What it does |
|---|---|
| `@SpringBootApplication` | Combines `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`. It bootstraps the entire Spring context. |
| `@ComponentScan` | Tells Spring where to find `@Component`, `@Service`, `@Repository`, `@Controller` beans. |
| `@EnableJpaRepositories` | Activates Spring Data JPA repository interfaces for automatic implementation. |
| `@EnableScheduling` | Enables `@Scheduled` method execution (cron jobs, periodic tasks). |

### OpenAPI Bean
The `customOpenAPI()` method configures Swagger to:
- Show "BookEVCharge API" as the title.
- Add a global **Bearer Auth** security scheme so you can test authenticated endpoints from Swagger UI.

**Access Swagger UI at**: `http://localhost:8080/api/swagger-ui.html`

---

## 4. Configuration (application.properties)

| Section | Key Properties | Purpose |
|---|---|---|
| Database | `spring.datasource.url=jdbc:h2:mem:bookevchargedb` | In-memory H2 database (data resets on restart) |
| JPA | `spring.jpa.hibernate.ddl-auto=create-drop` | Hibernate auto-creates tables on startup, drops on shutdown |
| JWT | `jwt.secret=...` (256-bit key) | Secret key for signing JWT tokens |
| JWT | `jwt.expiration=86400000` | Token valid for 24 hours (in milliseconds) |
| Server | `server.servlet.context-path=/api` | All endpoints are prefixed with `/api` |
| H2 Console | `spring.h2.console.enabled=true` | Web-based DB viewer at `/api/h2-console` |
| Rate Limiting | `resilience4j.ratelimiter.*` | 100 requests per minute per client (config present but not wired in code) |

---

## 5. Entity Layer (JPA / Hibernate)

### What is JPA?
**Java Persistence API** (JPA) is a specification for ORM (Object-Relational Mapping). **Hibernate** is the implementation. You write Java classes annotated with `@Entity`, and Hibernate maps them to database tables.

### Entity Relationship Diagram

```
┌──────────┐    1:N    ┌───────────┐    N:1    ┌──────────────┐
│   User   │◄─────────►│  Booking  │◄─────────►│ ChargingSlot │
└──────────┘           └───────────┘           └──────────────┘
     │                       │                        │
     │ 1:N                   │ 1:1                    │ N:1
     ▼                       ▼                        ▼
┌──────────┐          ┌──────────┐            ┌──────────┐
│  Review  │          │ Payment  │            │ Station  │
└──────────┘          └──────────┘            └──────────┘
                                                   │
                                    ┌──────────────┼──────────────┐
                                    │ 1:N          │ 1:N          │ 1:N
                                    ▼              ▼              ▼
                              ┌───────────┐ ┌──────────┐ ┌──────────┐
                              │ Connector │ │ Amenity  │ │ Facility │
                              └───────────┘ └──────────┘ └──────────┘
                                    │
                                    │ 1:N
                                    ▼
                              ┌──────────────┐     1:N    ┌──────────┐
                              │ ChargingSlot │◄──────────►│ TimeSlot │
                              └──────────────┘            └──────────┘
```

### Core Entities

#### `User.java`
- Implements Spring Security's `UserDetails` interface — this is critical because Spring Security uses it to determine who is logged in.
- **Key fields**: `username`, `email`, `password` (BCrypt-hashed), `role` (CUSTOMER/STATION_OWNER/ADMIN), vehicle info, GPS coordinates.
- **Relationships**: One-to-Many with Booking and Review.
- **Security methods**: `getAuthorities()` returns `ROLE_CUSTOMER`, `ROLE_ADMIN`, etc.

#### `Station.java`
- Represents a physical EV charging location.
- **Key fields**: `name`, `address`, GPS (`latitude`, `longitude`), `pricePerHour`, `availableSlots`, `averageRating`.
- **Relationships**: One-to-Many with ChargingSlot, Connector, Amenity, Facility, Review.

#### `ChargingSlot.java`
- An individual charger at a station.
- **Key fields**: `slotNumber`, `powerRatingKW`, `chargingType` (AC/DC), `status` (AVAILABLE/BOOKED/MAINTENANCE/INACTIVE).
- **Relationships**: belongs to Station and Connector; has many TimeSlots and Bookings.

#### `TimeSlot.java`
- A specific time window on a charging slot (e.g., 10:00–11:00).
- **Status**: AVAILABLE / BOOKED / BLOCKED.
- Belongs to a ChargingSlot.

#### `Booking.java`
- A reservation linking a User to a ChargingSlot for a time range.
- **Key fields**: `referenceNumber` (unique), `startTime`, `endTime`, `totalCost`, `status` (PENDING/CONFIRMED/ACTIVE/COMPLETED/CANCELLED/NO_SHOW).
- Has one Payment.

#### `Payment.java`
- Financial transaction for a booking.
- **Key fields**: `transactionId`, `amount`, `paymentMethod` (CREDIT_CARD/DEBIT_CARD/UPI/NET_BANKING/DIGITAL_WALLET/BANK_TRANSFER), `status` (PENDING→SUCCESS/FAILED/REFUNDED).
- One-to-One with Booking.

#### `Review.java`
- User rating/feedback for a station after completing a booking.
- **Key fields**: `rating` (1–5), `comment`, `isVerified`, `helpfulCount`.

#### `Connector.java`
- Type of plug available (Type2, CCS, CHAdeMO, Tesla Supercharger).
- Belongs to a Station; has many ChargingSlots.

#### `Amenity.java` & `Facility.java`
- Extra features at a station (WiFi, Restroom, Restaurant, Parking, etc.).

### Common JPA Patterns Used

```java
@PrePersist   // Runs before INSERT — sets createdAt/updatedAt
@PreUpdate    // Runs before UPDATE — updates updatedAt
@Builder.Default // Sets default value when using Lombok Builder
@Enumerated(EnumType.STRING) // Stores enum name ("PENDING") not ordinal (0)
```

### Indexing Strategy
Every entity uses `@Table(indexes = {...})` for performance:
- Users: indexed on `email`, `username`
- Stations: indexed on `latitude,longitude`, `name`
- Bookings: indexed on `user_id`, `charging_slot_id`, `status`, `reference_number`

---

## 6. Repository Layer (Spring Data JPA)

### What is Spring Data JPA?
You declare an **interface** extending `JpaRepository<Entity, ID>`, and Spring **auto-generates the implementation** at runtime. You get CRUD operations free. Custom queries use method naming conventions or `@Query`.

### Key Repositories

#### `UserRepository`
```java
Optional<User> findByEmail(String email);
Optional<User> findByUsername(String username);
boolean existsByEmail(String email);
boolean existsByUsername(String username);
```
Spring Data parses method names: `findByEmail` → `SELECT * FROM users WHERE email = ?`

#### `StationRepository`
```java
@Query(value = "SELECT * FROM stations WHERE is_active = true " +
    "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * " +
    "cos(radians(longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
    "sin(radians(latitude)))) <= :radiusKm ...", nativeQuery = true)
List<Station> findNearbyStations(@Param("latitude") Double lat, ...)
```
This uses the **Haversine formula** as a native SQL query to find stations within a radius. The formula calculates great-circle distance between two GPS points on Earth's surface.

#### `BookingRepository`
```java
boolean existsByChargingSlotIdAndStartTimeAndEndTime(...)
```
Used for **conflict detection** — prevents double-booking the same slot at the same time.

---

## 7. Service Layer (Business Logic)

### What is a Service?
`@Service` classes contain business logic. They sit between Controllers (HTTP) and Repositories (DB). They are **transactional** (`@Transactional`) meaning database operations are atomic.

### `UserService`
| Method | What it does |
|---|---|
| `registerUser(dto)` | Validates uniqueness, BCrypt-encodes password, creates User entity |
| `getUserById/ByEmail/ByUsername` | Lookups with proper exception throwing |
| `updateUserProfile(id, dto)` | Partial update (null fields are skipped) |
| `updateUserLocation(id, lat, lon)` | Saves GPS coordinates for "nearby" features |
| `convertToProfileDTO(user)` | Maps Entity → DTO (avoids exposing password, etc.) |

### `StationService`
| Method | What it does |
|---|---|
| `getAllStations()` | Returns all active stations |
| `getNearbyStations(lat, lon, radius)` | Uses Haversine query for proximity search |
| `createStation(dto)` | Admin-only: creates a new station |
| `updateStation(id, dto)` | Partial update of station details |
| `updateAvailableSlots(id, slots)` | Adjusts availability count |
| `updateStationRating(id, avg, count)` | Recalculates rating after a review |

### `CustomUserDetailsService`
Implements Spring Security's `UserDetailsService` interface:
```java
@Override
public UserDetails loadUserByUsername(String username) {
    return userRepository.findByUsername(username)
            .or(() -> userRepository.findByEmail(username))  // Tries email too!
            .orElseThrow(...)
}
```
This is invoked by Spring Security during authentication to load the user from the database.

---

## 8. Controller Layer (REST APIs)

### What is a RestController?
`@RestController` = `@Controller` + `@ResponseBody`. Every method returns JSON directly (no view resolution).

### `AuthenticationController` — `/auth/**`

| Endpoint | Method | Purpose |
|---|---|---|
| `/auth/register` | POST | Register new user → returns JWT token |
| `/auth/login` | POST | Authenticate → returns JWT token |
| `/auth/logout` | POST | Clears SecurityContext (client should discard token) |

**Registration Flow**:
1. Validate input (username/email uniqueness)
2. Encode password with BCrypt
3. Save user to DB
4. Generate JWT token
5. Return token + user profile

**Login Flow**:
1. `AuthenticationManager.authenticate()` triggers `CustomUserDetailsService.loadUserByUsername()`
2. Password compared via BCryptPasswordEncoder
3. If valid → generate JWT token
4. Return token + user profile

### `UserController` — `/users/**`

| Endpoint | Method | Purpose |
|---|---|---|
| `/users/profile` | GET | Get current authenticated user's profile |
| `/users/{userId}` | GET | Get any user's profile by ID |
| `/users/profile` | PUT | Update current user's profile |
| `/users/location` | PUT | Update current user's GPS location |

### `StationController` — `/stations/**`

| Endpoint | Method | Purpose |
|---|---|---|
| `/stations` | GET | List all active stations |
| `/stations/{id}` | GET | Get station details |
| `/stations/nearby` | GET | Find nearby stations by GPS + radius |
| `/stations/nearby/paginated` | GET | Same but with pagination |
| `/stations/city/{city}` | GET | Filter by city |
| `/stations` | POST | Create station (ADMIN only) |
| `/stations/{id}` | PUT | Update station (ADMIN only) |

---

## 9. DTO Layer (Data Transfer Objects)

### Why DTOs?
- **Security**: Never expose password hash, internal IDs, etc. to clients.
- **Flexibility**: API shape can differ from DB schema.
- **Validation**: DTOs carry `@NotBlank`, `@Email`, `@Size` annotations.

### Key DTOs

| DTO | Used For |
|---|---|
| `UserRegistrationDTO` | Input for registration (username, email, password, vehicle info) |
| `UserLoginDTO` | Input for login (emailOrUsername, password) |
| `UserProfileDTO` | Output: safe user profile (no password) |
| `AuthenticationResponse` | Output: JWT token + user profile after login/register |
| `StationDTO` | Input/Output for station CRUD |
| `BookingDTO` | Input: create a booking |
| `BookingResponseDTO` | Output: booking details with station/slot info |
| `ConnectorDTO` / `AmenityDTO` / `FacilityDTO` | Nested data inside StationDTO |

---

## 10. Security Layer (Spring Security + JWT)

### Concept: What is Spring Security?
Spring Security is a framework that intercepts every HTTP request and applies authentication (who are you?) and authorization (what can you do?). It works as a **filter chain** — a pipeline of filters that process the request before it reaches your controller.

### Concept: What is JWT?
**JSON Web Token** is a compact, URL-safe token containing:
- **Header**: Algorithm (HS512) + type (JWT)
- **Payload**: Claims (subject=username, issuedAt, expiration)
- **Signature**: HMAC-SHA512(header + payload, secret_key)

The server generates a token on login. The client stores it and sends it in every subsequent request as: `Authorization: Bearer <token>`. The server validates the signature without needing to store session state — this makes the app **stateless**.

### Component: `JwtTokenProvider`

```java
@Component
public class JwtTokenProvider {
    // Secret key from application.properties
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpirationMs; // 24 hours
    
    // Generates a signing key from the secret string
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }
    
    // Create token from Authentication object or username
    public String generateToken(Authentication auth) { ... }
    public String generateTokenFromUsername(String username) { ... }
    
    // Extract username from token payload
    public String getUsernameFromToken(String token) { ... }
    
    // Validate signature and expiration
    public boolean validateToken(String token) { ... }
    
    // Extract token from "Authorization: Bearer xxx" header
    public String getTokenFromRequest(HttpServletRequest request) { ... }
}
```

### Component: `JwtAuthenticationFilter`

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(request, response, filterChain) {
        // 1. Extract token from Authorization header
        String token = tokenProvider.getTokenFromRequest(request);
        
        // 2. Validate token
        if (token != null && tokenProvider.validateToken(token)) {
            // 3. Get username from token
            String username = tokenProvider.getUsernameFromToken(token);
            
            // 4. Load full user details from DB
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // 5. Create Authentication object and set in SecurityContext
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        
        // 6. Continue filter chain
        filterChain.doFilter(request, response);
    }
}
```

**Key Concept**: `OncePerRequestFilter` guarantees this filter runs exactly once per request, even if the request is internally forwarded.

### Component: `WebSecurityConfig`

This class configures the entire security pipeline:

```java
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Industry-standard password hashing
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
            .cors(...)              // Allow frontend origins
            .csrf(csrf.disable())   // Disabled because we use JWT (no cookies)
            .sessionManagement(STATELESS) // No server-side sessions
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()     // Public
                .requestMatchers(GET, "/api/stations/**").permitAll() // Public reads
                .requestMatchers(POST, "/api/stations/**").hasRole("ADMIN") // Admin only
                .requestMatchers("/api/users/**").authenticated() // Logged in users
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
```

### Authorization Matrix

| Endpoint Pattern | Access Level |
|---|---|
| `POST /auth/register`, `POST /auth/login` | Public (no token needed) |
| `GET /stations/**` | Public |
| `GET /bookings/**`, `POST /bookings/**` | Authenticated (any logged-in user) |
| `POST /stations/**`, `PUT /stations/**`, `DELETE /stations/**` | ADMIN role only |
| `/h2-console/**`, `/swagger-ui/**` | Public (development) |
| Everything else | Authenticated |

### CORS Configuration
```java
configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));
configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
configuration.setAllowCredentials(true);
```
This allows the React/Vite frontend to make cross-origin requests to the backend.

---

## 11. Exception Handling

### Concept: @ControllerAdvice
`@ControllerAdvice` is a global exception handler. Instead of try-catch in every controller method, Spring automatically routes exceptions here.

### Custom Exceptions

| Exception | HTTP Status | When Thrown |
|---|---|---|
| `ResourceNotFoundException` | 404 | Entity not found in DB |
| `ValidationException` | 400 | Business rule violation (e.g., duplicate email) |
| `BookingConflictException` | 409 | Time slot already booked |
| `PaymentException` | 400 | Payment processing failure |
| `UnauthorizedException` | 401 | Invalid/missing credentials |
| `LocationNotEnabledException` | 400 | User hasn't shared location |
| `BadCredentialsException` | 401 | Wrong password |
| `MethodArgumentNotValidException` | 400 | Bean validation failed (auto from `@Valid`) |

### ErrorResponse Structure
```json
{
  "status": 404,
  "message": "Station not found with ID: 99",
  "timestamp": "2026-06-06T10:30:00",
  "path": "/api/stations/99",
  "validationErrors": null
}
```

---

## 12. Utility Layer

### `LocationUtil`
- **Haversine formula**: Calculates distance between two GPS points on Earth's spherical surface.
- **Coordinate validation**: Ensures latitude ∈ [-90, 90] and longitude ∈ [-180, 180].
- **String parsing**: Converts "40.7128,-74.0060" to `Double[]`.

Used in `StationController` to compute distance from user to each station in nearby-search results.

---

## 13. Request Lifecycle — End-to-End Flow

### Example: User books a charging slot

```
1. CLIENT: POST /api/bookings
   Headers: { Authorization: "Bearer eyJhbGciOiJIUzUxMiJ9..." }
   Body: { "chargingSlotId": 5, "startTime": "2026-06-07T10:00", "endTime": "2026-06-07T12:00" }

2. TOMCAT receives request, passes to Spring Security Filter Chain

3. JwtAuthenticationFilter:
   - Extracts "eyJhbGci..." from header
   - Validates signature + expiration via JwtTokenProvider
   - Extracts username "john_doe" from token claims
   - Loads UserDetails from DB via CustomUserDetailsService
   - Sets Authentication in SecurityContext

4. AUTHORIZATION CHECK:
   - Path matches ".requestMatchers(POST, "/api/bookings/**").authenticated()"
   - SecurityContext has authenticated user → PASS

5. DispatcherServlet routes to BookingController.createBooking()

6. CONTROLLER:
   - Gets current user from SecurityContext
   - Calls BookingService.createBooking(userId, bookingDTO)

7. SERVICE:
   - Validates time slot availability (checks for conflicts)
   - Calculates total cost (duration × station.pricePerHour)
   - Generates unique reference number
   - Creates Booking entity, sets status=PENDING
   - Saves to DB via BookingRepository

8. REPOSITORY:
   - Hibernate generates INSERT SQL
   - H2/PostgreSQL executes it
   - Returns saved entity with generated ID

9. RESPONSE: Back up the chain → Controller → JSON serialization → HTTP 201 Created
   Body: { "id": 42, "referenceNumber": "BK-20260607-XXXX", "status": "PENDING", ... }
```

---

## 14. Key Concepts Explained

### Spring IoC (Inversion of Control) & Dependency Injection
- Spring creates and manages object lifecycles (called "beans").
- `@Autowired` / constructor injection tells Spring to automatically wire dependencies.
- You never do `new UserService()` — Spring creates it and injects UserRepository into it.

### @Transactional
- Wraps the method in a database transaction.
- If any exception occurs, all DB changes are **rolled back**.
- Ensures data consistency (e.g., booking + payment must both succeed or both fail).

### BCrypt Password Encoding
- One-way hash function with built-in salt.
- Even if the DB is compromised, passwords can't be reversed.
- Each hash is unique even for the same password (due to random salt).

### Stateless Authentication
- Traditional: Server stores session in memory (session ID in cookie).
- JWT: Server stores **nothing**. All state is in the token itself.
- Benefits: Horizontal scaling (any server can validate any token), no session storage needed.

### Pagination (Pageable)
- Spring Data JPA supports pagination via `Pageable` parameter.
- Clients send `?page=0&size=10&sort=name,asc`.
- Returns `Page<T>` with content, totalElements, totalPages, etc.

### N+1 Problem & Fetch Types
- `FetchType.LAZY`: Related entities loaded only when accessed (default for collections).
- `FetchType.EAGER`: Related entities loaded immediately with the parent (used for critical joins like Booking→User).

---

## 15. Database Schema (ER Diagram)

```sql
users (id PK, username UK, email UK, password, first_name, last_name, 
       phone_number UK, vehicle_type, vehicle_model, vehicle_license_plate UK,
       latitude, longitude, location_enabled, role, is_enabled, 
       is_account_non_locked, is_account_non_expired, is_credentials_non_expired,
       created_at, updated_at)

stations (id PK, name, description, address, city, state, postal_code,
          latitude, longitude, contact_number, email, operating_hours_start,
          operating_hours_end, is_24_7, total_slots, available_slots,
          average_rating, total_reviews, price_per_hour, image_url, is_active,
          created_at, updated_at)

connectors (id PK, station_id FK→stations, connector_type, description, quantity,
            created_at, updated_at)

charging_slots (id PK, station_id FK→stations, slot_number, connector_id FK→connectors,
               status, power_rating_kw, charging_type, is_reserved, created_at, updated_at)

time_slots (id PK, charging_slot_id FK→charging_slots, start_time, end_time,
            status, price_per_slot, created_at, updated_at)

bookings (id PK, user_id FK→users, charging_slot_id FK→charging_slots,
          reference_number UK, start_time, end_time, status, total_cost,
          is_notify_enabled, created_at, updated_at)

payments (id PK, booking_id FK→bookings UK, transaction_id UK, amount,
          payment_method, status, payment_gateway_response, failure_reason,
          processed_at, created_at, updated_at)

reviews (id PK, station_id FK→stations, user_id FK→users, booking_id FK→bookings,
         rating, comment, is_verified, helpful_count, created_at, updated_at)

amenities (id PK, station_id FK→stations, amenity_type, description, is_available,
           created_at, updated_at)

facilities (id PK, station_id FK→stations, facility_name, description, is_available,
            created_at, updated_at)
```

---

## 16. API Endpoint Summary

### Authentication (Public)
| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT |
| POST | `/api/auth/logout` | Logout (clear context) |

### Users (Authenticated)
| Method | Path | Description |
|---|---|---|
| GET | `/api/users/profile` | Get my profile |
| GET | `/api/users/{userId}` | Get user by ID |
| PUT | `/api/users/profile` | Update my profile |
| PUT | `/api/users/location?latitude=X&longitude=Y` | Update my GPS location |

### Stations (Public reads, Admin writes)
| Method | Path | Description |
|---|---|---|
| GET | `/api/stations` | List all active stations |
| GET | `/api/stations/{stationId}` | Get station details |
| GET | `/api/stations/nearby?latitude=X&longitude=Y&radiusKm=Z` | Find nearby |
| GET | `/api/stations/nearby/paginated?latitude=X&longitude=Y&radiusKm=Z&page=0&size=10` | Paginated nearby |
| GET | `/api/stations/city/{city}` | Filter by city |
| POST | `/api/stations` | Create station (Admin) |
| PUT | `/api/stations/{stationId}` | Update station (Admin) |

---

## 17. Enhancements Applied

The following improvements have been implemented in this codebase:

1. **Data Initializer** — Seeds the database with sample stations, connectors, slots, amenities and facilities on startup so the app is immediately usable for development/testing.

2. **Booking Service & Controller** — Full booking CRUD with conflict detection, cost calculation, and status management.

3. **Missing `@PreAuthorize` on method-level security** — Added `@EnableMethodSecurity` to `WebSecurityConfig` so `@PreAuthorize` annotations on controllers actually work.

---

## Summary

BookEVCharge is a well-structured Spring Boot 3.4 application following industry-standard layered architecture:

```
HTTP → Security Filter → Controller → Service → Repository → Database
```

Key design decisions:
- **JWT for stateless auth** — scales horizontally, no session store needed
- **Spring Data JPA** — eliminates boilerplate SQL
- **Haversine queries** — geospatial search without PostGIS
- **DTO pattern** — clean API contracts, no entity leakage
- **Global exception handling** — consistent error responses
- **Swagger/OpenAPI** — self-documenting APIs
- **Builder pattern (Lombok)** — fluent object construction
- **Database indexing** — performance-optimized queries

The application is production-ready with proper separation of concerns, making it easy to extend with new features like real payment gateway integration, push notifications, or a mobile app backend.

