# Copilot Instructions - Spring Boot Employee Management Demo

## Project Overview

This is a Spring Boot 3.2.0 (Java 21) REST API application for managing Employee and Library entities. The project follows a layered architecture pattern with comprehensive security, logging, and testing.

**Key Stack**: Spring Boot 3.2.0, Java 21, Spring Security (Basic Auth), H2 in-memory DB, SLF4J/Logback, JUnit 5

## Architecture & Layer Responsibilities

### 1. **Entity Layer** (`src/main/java/com/employee/demo/entity/`)
- **Pattern**: Lombok-decorated JPA entities with `@Entity` and `@Table` annotations
- **Timestamps**: Use `Long` type (milliseconds since epoch), auto-set in service layer, NOT in entity
- **Unique Fields**: Employee.number and Library.bookId are unique columns
- **Example**: `@Column(name = "number", nullable = false, unique = true)`

### 2. **Repository Layer** (`src/main/java/com/employee/demo/repository/`)
- **Pattern**: Extend `JpaRepository<Entity, Long>` from Spring Data JPA
- **Custom Methods**: Add minimal custom queries for unique field lookups (e.g., `findByNumber()`, `existsByBookId()`)
- **No Business Logic**: Keep repositories pure data access—business logic belongs in services
- **Example**:
  ```java
  @Repository
  public interface EmployeeRepository extends JpaRepository<Employee, Long> {
      Optional<Employee> findByNumber(String number);
      boolean existsByNumber(String number);
  }
  ```

### 3. **Service Layer** (`src/main/java/com/employee/demo/service/`)
- **Decorators**: Always use `@Service`, `@Transactional`, `@Slf4j` (Lombok)
- **Responsibilities**:
  - Business logic (validation, duplicate checks)
  - Timestamp management (set `createdAt` on insert, `updatedAt` on update)
  - Transaction boundaries
  - Exception handling and meaningful error messages
- **Logging**: Log at INFO level on method entry; log errors with context
- **Duplicate Detection**: Throw `IllegalArgumentException` for business rule violations
- **Not Found Cases**: Throw `RuntimeException` with "Entity not found" message
- **Example Pattern**:
  ```java
  public Employee createEmployee(Employee employee) {
      log.info("Creating new employee with number: {}", employee.getNumber());
      if (employeeRepository.existsByNumber(employee.getNumber())) {
          throw new IllegalArgumentException("Employee with this number already exists");
      }
      employee.setCreatedAt(System.currentTimeMillis());
      employee.setUpdatedAt(System.currentTimeMillis());
      return employeeRepository.save(employee);
  }
  ```

### 4. **Controller Layer** (`src/main/java/com/employee/demo/controller/`)
- **Decorators**: `@RestController`, `@RequestMapping("/endpoint")`, `@Slf4j`
- **HTTP Methods**:
  - GET: fetch data, return 200 or 404
  - POST: create, return 201 (CREATED) on success
  - PUT: update, return 200 or 404
  - DELETE: remove, return 200 or 404
- **Response Pattern**: Use `ResponseEntity<?>`  with try-catch blocks
- **Error Codes**:
  - 200: Success (GET, PUT, DELETE success)
  - 201: Created (POST success)
  - 400: Bad request (IllegalArgumentException from service)
  - 401: Unauthorized (missing Basic Auth)
  - 404: Not found (RuntimeException from service)
- **Logging**: Log endpoint entry at INFO level
- **Example Pattern**:
  ```java
  @PostMapping
  public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
      log.info("POST /api/employees - Creating new employee");
      try {
          Employee created = employeeService.createEmployee(employee);
          return ResponseEntity.status(HttpStatus.CREATED).body(created);
      } catch (IllegalArgumentException e) {
          return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
      }
  }
  ```

## Spring Boot 3.2.0 Specific Patterns

### Jakarta EE (NOT javax)
- **All imports use `jakarta.persistence.*`** (NOT `javax.persistence.*`)
- Spring Boot 3.x migrated from Java EE to Jakarta EE
- Common mistake: forgetting to update imports when migrating code

### Security Configuration (SecurityFilterChain)
- **NO `extends WebSecurityConfigurerAdapter`** (deprecated in Spring Security 6.x)
- Use `@Bean SecurityFilterChain filterChain(HttpSecurity http)` method instead
- **Key Methods**:
  - `.csrf().disable()` for API testing
  - `.authorizeHttpRequests()` (NOT `authorizeRequests()`)
  - `.requestMatchers()` (NOT `antMatchers()`)
  - `.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)` for APIs
  - `.httpBasic()` for Basic Authentication
- **H2 Console**: Always permit `/h2-console/**` without auth for debugging
- **In-memory Users**: Use `InMemoryUserDetailsManager` with `BCryptPasswordEncoder`
- **Example**:
  ```java
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
      http.csrf().disable()
          .authorizeHttpRequests()
              .requestMatchers("/h2-console/**").permitAll()
              .anyRequest().authenticated()
          .and().httpBasic()
          .and().sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
      return http.build();
  }
  ```

## Key Conventions

### Timestamps
- **Type**: `Long` (milliseconds since epoch)
- **Management**: Set in service layer, NOT in entity constructors
- **Fields**: `@Column(name = "created_at", nullable = false, updatable = false)` and `@Column(name = "updated_at")`
- **Auto-value**: `private Long createdAt = System.currentTimeMillis();` works as default, but service layer sets explicitly

### Unique Constraints
- **Employee**: `number` field is unique
- **Library**: `bookId` field is unique
- **Validation**: Check existence in service before insert (e.g., `existsByNumber()`)
- **Error**: Throw `IllegalArgumentException` if duplicate

### Logging
- **Import**: `import lombok.extern.slf4j.Slf4j;` on class
- **Levels**:
  - `DEBUG`: For application logic (com.employee.demo package)
  - `INFO`: For key operations (method entry, important events)
  - `ERROR`: For exceptions and failures
- **Pattern**: Include context (IDs, values) in log messages

### Testing Patterns

#### Repository Tests (`@DataJpaTest`)
- Test CRUD operations: save, find, update, delete
- Test custom queries: `findByNumber()`, `existsByBookId()`
- No service or controller layer involved
- Example: Test duplicate unique constraints, findAll

#### Service Tests (`@SpringJUnitConfig @DataJpaTest`)
- **Reflection-based Injection** (workaround for private fields):
  ```java
  @BeforeEach
  public void setUp() {
      employeeService = new EmployeeService();
      try {
          java.lang.reflect.Field field = EmployeeService.class.getDeclaredField("employeeRepository");
          field.setAccessible(true);
          field.set(employeeService, employeeRepository);
      } catch (Exception e) {
          log.error("Failed to inject repository", e);
      }
  }
  ```
- Test business logic: duplicate detection, not-found errors
- Test transaction behavior (@Transactional)
- Verify exception types (IllegalArgumentException vs RuntimeException)

#### Controller Tests (`@SpringBootTest @AutoConfigureMockMvc`)
- Mock services with `@MockBean`
- Use `@WithMockUser` for authentication
- Test HTTP status codes: 200, 201, 404, 400
- Test request/response JSON serialization
- Example:
  ```java
  @Test
  @WithMockUser(roles = "USER")
  public void testCreateEmployee() throws Exception {
      when(employeeService.createEmployee(any(Employee.class))).thenReturn(testEmployee);
      mockMvc.perform(post("/api/employees")
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(testEmployee)))
          .andExpect(status().isCreated())
          .andExpect(jsonPath("$.name").value("John Doe"));
  }
  ```

## Configuration Files

### pom.xml
- **Java Version**: 21 (set in `<java.version>` and `maven.compiler.plugin`)
- **Spring Boot Parent**: 3.2.0
- **Key Dependencies**: spring-boot-starter-web, spring-boot-starter-data-jpa, spring-boot-starter-security, h2, lombok, spring-boot-starter-test, spring-security-test
- **Exclude Lombok**: From spring-boot-maven-plugin repackage to keep final JAR lightweight

### application.yml
- **Server**: port 8080, context-path /api
- **Database**: jdbc:h2:mem:testdb, Hibernate DDL create-drop, H2 console enabled
- **Logging**: DEBUG for com.employee.demo, INFO for root
- **File Output**: logs/application.log

### logback-spring.xml
- **Appenders**: CONSOLE (console output) and FILE (rolling file appender)
- **Rolling Policy**: 10MB per file, 30-day history, 1GB total cap
- **Pattern**: `%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`

## When Adding New Features

### New CRUD Entity
1. Create **Entity** class: Lombok @Data @Builder, JPA @Entity, unique fields with unique=true
2. Create **Repository**: Extend JpaRepository, add findBy* and existsBy* methods
3. Create **Service**: @Service @Transactional @Slf4j, implement CRUD with logging and timestamp management
4. Create **Controller**: @RestController @RequestMapping, implement GET/POST/PUT/DELETE with ResponseEntity<?> and error handling
5. Create **Tests**: *RepositoryTest, *ServiceTest, *ControllerTest following patterns above
6. **Security**: No additional changes if using default in-memory auth—all endpoints auto-secured

### New Validation Rule
1. Add check in **Service** layer (NOT controller)
2. Throw `IllegalArgumentException` for business rule violations
3. Catch in **Controller** and return 400 BAD REQUEST
4. Add **test** in ServiceTest to verify exception is thrown

## Common Pitfalls to Avoid

1. ❌ Using `javax.persistence` instead of `jakarta.persistence` in Spring Boot 3.x
2. ❌ Setting timestamps in entity constructors instead of service layer
3. ❌ Putting business logic in controllers instead of services
4. ❌ Using `@Autowired` on private fields in tests without reflection injection
5. ❌ Forgetting `@Transactional` on service methods
6. ❌ Not catching business exceptions (IllegalArgumentException) in controllers
7. ❌ Returning ResponseEntity.ok() for 404 scenarios—use ResponseEntity.status(HttpStatus.NOT_FOUND)
8. ❌ Putting validation in entity instead of service layer
9. ❌ Forgetting to set `updatedAt` on update operations
10. ❌ Using `extends WebSecurityConfigurerAdapter` (Spring Security 6.x removed this)

## Build & Run Commands

```bash
# Build without running tests
mvn clean install -q

# Run tests
mvn test

# Run specific test class
mvn test -Dtest=EmployeeServiceTest

# Start application
mvn spring-boot:run -DskipTests

# Package as JAR
mvn clean package

# Run packaged JAR
java -jar target/employee-demo-1.0.0.jar
```

## API Access

- **Base URL**: http://localhost:8080/api
- **Auth**: Basic Auth with username:password (user/password or admin/admin)
- **H2 Console**: http://localhost:8080/h2-console (no auth required)
- **Example cURL**: `curl -X GET http://localhost:8080/api/employees -u user:password`

## Key Files Reference

| File | Purpose |
|------|---------|
| `SecurityConfig.java` | Spring Security configuration, in-memory users, BasicAuth setup |
| `EmployeeService.java` | Business logic, timestamp management, duplicate validation |
| `EmployeeController.java` | REST endpoints, error handling, response mapping |
| `EmployeeRepository.java` | Data access, custom queries |
| `application.yml` | Server config, database URL, logging levels |
| `logback-spring.xml` | Logging configuration, file rolling policy |

## IDE Debugging Tips

1. Set breakpoint in service layer to inspect business logic flow
2. Check `logs/application.log` for detailed execution traces
3. Use H2 Console to inspect database state at any time
4. Run tests with `mvn test` to catch regressions early
5. Use `@WithMockUser` in controller tests to simulate authenticated requests

## Questions to Ask When Implementing

- Is this logic in the right layer (entity/repo/service/controller)?
- Does this entity need timestamps? (Yes if tracking create/update)
- Should this throw IllegalArgumentException (business rule) or RuntimeException (system error)?
- Is this a 400 (bad request) or 404 (not found) scenario?
- Is this tested in the appropriate layer (*RepositoryTest, *ServiceTest, or *ControllerTest)?
- Have I added `@Slf4j` and logging statements?
- Is the endpoint secured by Spring Security (it should be by default)?
