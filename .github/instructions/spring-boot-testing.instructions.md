---
description: 'Comprehensive Spring Boot testing guidelines using JUnit 5, Cucumber 7.x, AssertJ, and Mockito for unit, integration, and BDD testing'
applyTo: '**/*.java'
---

# Spring Boot Testing Instructions

Follow these guidelines for testing Spring Boot applications using the latest tools and best practices (Spring Boot 4.x, JUnit 5, Cucumber 7.x, AssertJ, Mockito).

## Testing Strategy

Use a multi-layered testing approach:
- **Unit Tests**: Test individual components in isolation (domain logic, services, utilities)
- **Integration Tests**: Test component interactions (repositories, REST APIs, external services)
- **BDD Tests**: Use Cucumber for acceptance testing and feature verification

## Unit Testing

### General Rules

- Use JUnit 5 (Jupiter) for all unit tests
- Use AssertJ for fluent assertions instead of JUnit assertions
- Use Mockito for mocking dependencies
- Follow AAA pattern: Arrange, Act, Assert
- One assertion concept per test method
- Use descriptive test method names following `should_ExpectedBehavior_When_StateUnderTest` pattern
- Keep tests simple, readable, and maintainable

### Domain Layer Testing

- Test domain entities, value objects, and domain services in isolation
- Do not use Spring context for domain tests (use `@Test` not `@SpringBootTest`)
- Mock repository ports when testing domain services
- Validate business rules and invariants
- Test exception scenarios (ValidationException, DomainException, etc.)

Example:
```java
@Test
void should_ThrowException_When_EmailIsInvalid() {
    assertThatThrownBy(() -> new Email("invalid-email"))
        .isInstanceOf(InvalidEmailException.class)
        .hasMessageContaining("Invalid email format");
}
```

### Application Layer Testing

- Use `@WebMvcTest` for controller tests (lightweight, fast)
- Mock service layer dependencies with `@MockBean`
- Test HTTP request/response handling, validation, serialization
- Verify status codes, response bodies, headers
- Use `RestTestClient` with `bindTo(MockMvc)` for REST endpoint testing

Example:
```java
@WebMvcTest(ClientController.class)
class ClientControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ClientService clientService;
    
    private RestTestClient client;
    
    @BeforeEach
    void setup() {
        client = RestTestClient.bindTo(mockMvc).build();
    }
    
    @Test
    void should_ReturnCreatedStatus_When_ClientIsRegistered() {
        Client newClient = new Client("John", "Doe", "john.doe@gmail.com", "+1234567890");
        
        when(clientService.register(any(Client.class)))
            .thenReturn(new Client(1L, "John", "Doe", "john.doe@gmail.com", "+1234567890"));
        
        client.post()
            .uri("/api/clients")
            .body(newClient)
            .exchange()
            .expectStatus().isCreated()
            .expectBody(Client.class)
            .value(client -> {
                assertThat(client.id()).isNotNull();
                assertThat(client.email()).isEqualTo("john.doe@gmail.com");
            });
        
        verify(clientService).register(any(Client.class));
    }
}
```

## Integration Testing

### Repository Testing

- Use `@DataJpaTest` for JPA repository tests with in-memory database
- Use H2 in-memory database for fast repository testing
- Test custom queries, pagination, and complex database operations
- Verify data persistence and retrieval
- Mock repository when testing service layer

Example with @DataJpaTest:
```java
@DataJpaTest
class ClientRepositoryTest {
    
    @Autowired
    private ClientRepository repository;
    
    @Test
    void should_SaveAndRetrieveClient_When_ValidDataProvided() {
        Client client = new Client("John", "Doe", "john.doe@gmail.com", "+1234567890");
        
        Client saved = repository.save(client);
        
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
            .isPresent()
            .get()
            .satisfies(c -> {
                assertThat(c.getEmail()).isEqualTo("john.doe@gmail.com");
                assertThat(c.getFirstName()).isEqualTo("John");
            });
    }
}
```

Example mocking repository in service tests with Lombok Builder:
```java
class ClientServiceTest {
    
    @Mock
    private ClientRepository repository;
    
    @InjectMocks
    private ClientService service;
    
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void should_ReturnClient_When_ClientExists() {
        // Use Lombok @Builder for test entity creation (add @Builder to JPA entity)
        ClientJpaEntity entity = ClientJpaEntity.builder()
            .id(UUID.randomUUID())
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@gmail.com")
            .phoneNumber("+1234567890")
            .status(ClientStatus.ACTIVE)
            .createdDate(LocalDateTime.now())
            .updatedDate(LocalDateTime.now())
            .build();
            
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        
        Optional<Client> result = service.findById(1L);
        
        // Chain assertions using satisfies() for better readability
        assertThat(result).isPresent();
        assertThat(result.get()).satisfies(client -> {
            assertThat(client.emailAddress().email()).isEqualTo("john.doe@gmail.com");
            assertThat(client.firstNameValue()).isEqualTo("John");
            assertThat(client.lastNameValue()).isEqualTo("Doe");
        });
        verify(repository).findById(1L);
    }
}
```

**Important**: Only add `@Builder` to infrastructure/test objects (JPA entities, DTOs), NOT to domain entities. Domain layer must remain framework-agnostic.

### REST API Integration Testing

- Use `@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)` for full integration tests
- Use `RestTestClient` (Spring Framework 7+) as the unified API for testing REST endpoints
- Test complete request-response cycles with real dependencies
- Verify authentication, authorization, and security constraints
- Mock external dependencies (databases, external APIs) for integration tests
- See RestTestClient section below for detailed examples and five testing approaches

## BDD Testing with Cucumber

### Feature Files

- Write feature files in Gherkin syntax under `src/test/resources/features/`
- Use descriptive scenario names that reflect business requirements
- Use Given-When-Then structure consistently
- Use scenario outlines for data-driven tests
- Use tables for structured test data
- Keep scenarios focused on a single feature or behavior

Example:
```gherkin
Feature: Client management operations

  Scenario: Register new client
    Given The user wants to register a client with the following details:
      | First Name | Last Name | Email              | Phone Number |
      | John       | Doe       | john.doe@gmail.com | +1234567890  |
    When The user submits the registration request
    Then The client should be successfully registered with message: "Client created successfully"
```

### Step Definitions

- Create step definition classes in `src/test/java/**/steps/` package
- Use `@CucumberContextConfiguration` with `@SpringBootTest` for Spring integration
- Share state between steps using instance variables or context classes
- Use DataTables for parsing table data from feature files
- Implement reusable step definitions for common operations
- Use `RestTestClient` for API testing in step definitions

### Cucumber Configuration

- Create test runner with `@Suite` and `@IncludeEngines("cucumber")`
- Configure plugins: `pretty`, `html:target/cucumber-reports/Cucumber.html`, `json:target/cucumber-reports/Cucumber.json`
- Use `@SelectClasspathResource("features")` to specify feature location
- Generate reports in JSON and HTML formats for CI/CD integration

Example test runner configuration:
```java
package io.growtogether.com.user.application.configuration;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.core.options.Constants.PLUGIN_PROPERTY_NAME;
import static io.cucumber.core.options.Constants.GLUE_PROPERTY_NAME;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "html:target/cucumber-reports/Cucumber.html")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "json:target/cucumber-reports/Cucumber.json")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "io.growtogether.com.user.application.steps")
public class RunCucumberTest {
}
```

Configuration properties:
- `PLUGIN_PROPERTY_NAME`: Configure output formats and report locations
- `GLUE_PROPERTY_NAME`: Specify package where step definitions are located
- Feature files location: `src/test/resources/features/`
- Step definitions location: `src/test/java/**/steps/`

## RestTestClient - Unified Testing API (Spring Framework 7+)

RestTestClient is the modern, unified API for testing REST endpoints in Spring applications. It combines the best features of MockMvc and WebTestClient into one consistent, fluent interface.

### Overview

- **Unified API**: One consistent testing interface across all test types
- **Fluent and Readable**: Chain methods for clear, expressive tests
- **Type-Safe**: Strong typing with generics and ParameterizedTypeReference
- **Flexible**: Supports unit tests, slice tests, and full integration tests
- **Modern**: Built for Spring Framework 7 and Spring Boot 4

### Five Testing Approaches

#### 1. Unit Testing with bindToController

Pure unit testing without Spring context - fastest approach:

```java
class TodoSimpleControllerTest {
    
    private RestTestClient client;
    
    @BeforeEach
    void setup() {
        client = RestTestClient.bindToController(new TodoSimpleController())
            .build();
    }
    
    @Test
    void shouldReturnAllTodos() {
        List<Todo> todos = client.get()
            .uri("/api/todos/simple/")
            .exchange()
            .expectStatus().isOk()
            .expectBody(new ParameterizedTypeReference<List<Todo>>() {})
            .returnResult()
            .getResponseBody();
        
        assertThat(todos).hasSize(1);
        assertThat(todos.get(0).title()).isEqualTo("First Todo");
    }
}
```

**Important**: For controllers with dependencies, mock them manually (no `@MockBean` without Spring):

```java
class TodoControllerUnitTest {
    
    private RestTestClient client;
    private TodoService todoService;
    
    @BeforeEach
    void setup() {
        todoService = Mockito.mock(TodoService.class);
        when(todoService.findAll())
            .thenReturn(List.of(new Todo(1L, 1L, "Test Todo", true)));
        
        client = RestTestClient.bindToController(new TodoController(todoService))
            .build();
    }
    
    @Test
    void shouldListTodos() {
        client.get().uri("/api/todos/")
            .exchange()
            .expectStatus().isOk()
            .expectBody(new ParameterizedTypeReference<List<Todo>>() {})
            .value(todos -> assertThat(todos).hasSize(1));
    }
}
```

**When to use**: Quick unit tests for controller logic without Spring features

#### 2. Spring MVC Testing with bindTo(MockMvc)

Test with Spring MVC features (validation, security, exception handling):

```java
@WebMvcTest(TodoController.class)
class TodoControllerMvcTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TodoService todoService;
    
    @Test
    void shouldValidateInput() {
        RestTestClient client = RestTestClient.bindTo(mockMvc).build();
        
        // Test validation - empty title should fail
        client.post()
            .uri("/api/todos/")
            .body(new Todo(null, null, "", false))
            .exchange()
            .expectStatus().isBadRequest();
    }
    
    @Test
    void shouldHandleSecurityConstraints() {
        RestTestClient client = RestTestClient.bindTo(mockMvc).build();
        
        client.get()
            .uri("/api/admin/todos/")
            .exchange()
            .expectStatus().isUnauthorized();
    }
}
```

**When to use**: Testing validation, security, or Spring MVC configurations

#### 3. Application Context Testing with bindToApplicationContext

Full Spring context without web server:

```java
@SpringBootTest
class TodoControllerContextTest {
    
    @Autowired
    private WebApplicationContext context;
    
    private RestTestClient client;
    
    @BeforeEach
    void setup() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }
    
    @Test
    void shouldIntegrateWithRealServices() {
        List<Todo> todos = client.get()
            .uri("/api/todos/")
            .exchange()
            .expectStatus().isOk()
            .expectBody(new ParameterizedTypeReference<List<Todo>>() {})
            .returnResult()
            .getResponseBody();
        
        assertThat(todos).isNotEmpty();
    }
}
```

**When to use**: Integration tests with real services but no HTTP server

#### 4. Server-Based Testing with bindToServer

Full end-to-end testing with running server:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TodoControllerServerTest {
    
    @LocalServerPort
    private int port;
    
    private RestTestClient client;
    
    @BeforeEach
    void setup() {
        client = RestTestClient.bindToServer()
            .baseUrl("http://localhost:" + port)
            .build();
    }
    
    @Test
    void shouldPerformFullCrudOperations() {
        Todo newTodo = new Todo(null, 1L, "E2E Test Todo", false);
        
        // Create
        Todo created = client.post()
            .uri("/api/todos/")
            .body(newTodo)
            .exchange()
            .expectStatus().isCreated()
            .expectBody(Todo.class)
            .returnResult()
            .getResponseBody();
        
        assertThat(created.id()).isNotNull();
        
        // Read
        client.get()
            .uri("/api/todos/{id}", created.id())
            .exchange()
            .expectStatus().isOk()
            .expectBody(Todo.class)
            .value(todo -> assertThat(todo.title()).isEqualTo("E2E Test Todo"));
        
        // Update
        Todo updated = new Todo(created.id(), 1L, "Updated Todo", true);
        client.put()
            .uri("/api/todos/{id}", created.id())
            .body(updated)
            .exchange()
            .expectStatus().isOk();
        
        // Delete
        client.delete()
            .uri("/api/todos/{id}", created.id())
            .exchange()
            .expectStatus().isNoContent();
    }
}
```

**When to use**: End-to-end tests, testing with real HTTP stack

#### 5. External API Testing with bindToServer

Test external REST APIs or microservices:

```java
class ExternalApiTest {
    
    private RestTestClient client;
    
    @BeforeEach
    void setup() {
        client = RestTestClient.bindToServer()
            .baseUrl("https://jsonplaceholder.typicode.com")
            .build();
    }
    
    @Test
    void shouldCallExternalApi() {
        client.get()
                .uri("/todos/1")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.userId").isEqualTo(1)
            .jsonPath("$.id").isEqualTo(1)
            .jsonPath("$.title").exists();
    }
}
```

**When to use**: Testing external API integrations or contract testing

### RestTestClient Best Practices

- Use `bindToController` for fast unit tests
- Use `bindTo(MockMvc)` when you need Spring MVC features
- Use `bindToApplicationContext` for integration tests without server overhead
- Use `bindToServer` for complete end-to-end testing
- Prefer `expectBody(Class)` for single objects and `ParameterizedTypeReference` for collections
- Use `value()` for inline assertions with AssertJ
- Chain assertions for better readability
- Use `jsonPath()` for flexible JSON response verification

### Common Patterns

**Test error responses:**
```java
// In your test method
client.get()
    .uri("/api/todos/{id}", 999L)
    .exchange()
    .expectStatus().isNotFound()
    .expectBody()
    .jsonPath("$.message").value(msg -> assertThat(msg).contains("not found"));
```

**Test with headers:**
```java
// In your test method
client.get()
    .uri("/api/todos/")
    .header("Authorization", "Bearer " + token)
    .header("Accept", "application/json")
    .exchange()
    .expectStatus().isOk()
    .expectHeader().contentType(MediaType.APPLICATION_JSON);
```

**Test pagination:**
```java
// In your test method
client.get()
    .uri("/api/todos?page=0&size=10")
    .exchange()
    .expectStatus().isOk()
    .expectHeader().exists("X-Total-Count")
    .expectBody(new ParameterizedTypeReference<List<Todo>>() {})
    .value(todos -> assertThat(todos).hasSizeLessThanOrEqualTo(10));
```

## Testing Best Practices

### Mocking

- Use `@Mock` for unit tests, `@MockBean` for Spring integration tests
- Verify mock interactions with `verify()` when testing side effects
- Use `ArgumentCaptor` to verify method arguments
- Prefer stubbing with specific arguments over lenient stubbing
- Reset mocks between tests if needed

### Assertions

- Use AssertJ for fluent and readable assertions
- Chain assertions for better readability
- Use specific assertion methods: `hasSize()`, `containsExactly()`, `hasFieldOrPropertyWithValue()`
- Use `assertThatThrownBy()` for exception testing
- Group related assertions with `assertThat().satisfies()`

### Test Data Management

- **Use Lombok `@Builder` for test object creation** - Create test entities/DTOs with builders for cleaner, more maintainable test setup
- **Chain assertions** using AssertJ's `satisfies()` method for grouped validation
- Create test data fixtures for reusable test objects
- Use meaningful test data that reflects real-world scenarios
- Avoid magic numbers and strings; use named constants
- Clean up test data after each test to ensure isolation
- **Note**: Do NOT add `@Builder` to domain classes - domain layer must remain framework-agnostic. Use builders only for test infrastructure objects (JPA entities, DTOs, test fixtures)

### Performance and Optimization

- Use `@DirtiesContext` sparingly as it's expensive
- Reuse Spring context across tests when possible
- Use `@MockBean` instead of `@Autowired` real beans when appropriate
- Run fast unit tests before slow integration tests
- Use test slices (`@WebMvcTest`, `@DataJpaTest`) instead of `@SpringBootTest` when possible

### Test Organization

- Place unit tests in same package structure as source code
- Organize integration tests in separate package (e.g., `integration`)
- Group BDD step definitions by feature or domain
- Use nested test classes (`@Nested`) for grouping related tests
- Follow consistent naming: `*Test.java` for unit tests, `*IT.java` for integration tests

### Code Coverage

- Aim for minimum 80% code coverage for domain and application layers
- Focus on meaningful coverage, not just hitting percentage targets
- Exclude configuration classes and DTOs from coverage requirements
- Use JaCoCo for coverage reporting
- Review coverage reports in CI/CD pipeline

## Dependencies to Use

### Maven Dependencies

Add these dependencies to your `pom.xml`:

```xml
<properties>
    <!-- Use latest stable versions -->
    <cucumber.version>7.x.x</cucumber.version>
    <junit.version>5.x.x</junit.version>
</properties>

<dependencies>
    <!-- Spring Boot Test Starter (includes JUnit 5, Mockito, AssertJ) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Cucumber Dependencies -->
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-java</artifactId>
        <scope>test</scope>
    </dependency>
    
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-spring</artifactId>
        <scope>test</scope>
    </dependency>
    
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-junit-platform-engine</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- H2 Database for testing -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <!-- Cucumber BOM for version management -->
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-bom</artifactId>
            <version>${cucumber.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        
        <!-- JUnit BOM for version management -->
        <dependency>
            <groupId>org.junit</groupId>
            <artifactId>junit-bom</artifactId>
            <version>${junit.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**Version Selection Guidelines:**
- Use Cucumber 7.x for JUnit Platform integration
- Use JUnit 5.9+ for compatibility with Spring Boot 3.x/4.x
- Check Maven Central for latest stable versions
- Verify compatibility with your Spring Boot version

### Essential Dependencies Summary

**Included in spring-boot-starter-test:**
- JUnit 5 (Jupiter) - Test framework
- Mockito - Mocking framework
- AssertJ - Fluent assertions
- Spring Test - Spring testing utilities

**Cucumber dependencies (add separately):**
- `cucumber-java` - Core Cucumber for Java
- `cucumber-spring` - Spring integration for Cucumber
- `cucumber-junit-platform-engine` - JUnit Platform integration

**Additional testing dependencies:**
- `h2` - In-memory database for testing

## Build and Verification

### Verification Checklist

Before committing code, verify:
- ✅ All unit tests pass: `mvn test`
- ✅ All integration tests pass: `mvn verify`
- ✅ Cucumber scenarios pass: `mvn test -Dtest=RunCucumberTest`
- ✅ Code coverage meets threshold: Check `target/site/jacoco/index.html`
- ✅ No compiler warnings: `mvn clean compile test-compile`
- ✅ Test reports generated: Check `target/cucumber-reports/` and `target/surefire-reports/`


## Reference Documentation

- JUnit 5: https://junit.org/junit5/docs/current/user-guide/
- AssertJ: https://assertj.github.io/doc/
- Cucumber: https://cucumber.io/docs/cucumber/
- Spring Boot Testing: https://docs.spring.io/spring-boot/reference/testing/index.html
- RestTestClient (Spring Framework 7+): https://docs.spring.io/spring-framework/reference/testing/resttestclient.html
- RestTestClient Guide (Dan Vega): https://www.danvega.dev/blog/spring-framework-7-rest-test-client

