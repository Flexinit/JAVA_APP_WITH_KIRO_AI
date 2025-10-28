# Java Reactive Programming Standards

## Technology Stack

- **Framework**: Java Spring Boot with Eclipse Vert.x for reactive programming
- **Programming Paradigm**: Functional programming with declarative approach
- **Principles**: DRY (Don't Repeat Yourself) and KISS (Keep It Simple, Stupid)

## Core Guidelines

### Reactive Programming with Vert.x

- Use Vert.x for all asynchronous and reactive operations
- Leverage Vert.x event loop for non-blocking I/O operations
- Implement reactive streams using Vert.x Future and Promise patterns
- Use Vert.x Web for HTTP routing and request handling

### Functional Programming Approach

- Prefer immutable data structures and pure functions
- Use Java 8+ functional interfaces (Function, Supplier, Consumer, Predicate)
- Implement method chaining and fluent APIs where appropriate
- Avoid side effects in business logic functions

### Declarative Programming Style

- Use declarative configuration over imperative code
- Leverage Spring Boot's auto-configuration capabilities
- Implement configuration through annotations and properties files
- Use declarative transaction management with @Transactional

### DRY Principle Implementation

- Extract common functionality into reusable utility classes
- Use Spring's dependency injection to avoid code duplication
- Create generic reactive handlers and processors
- Implement shared validation and error handling patterns

### KISS Principle Application

- Keep reactive chains simple and readable
- Avoid deeply nested callback structures
- Use meaningful method and variable names
- Break complex operations into smaller, focused functions

## Code Structure Patterns

### Reactive Service Layer
```java
@Service
public class ReactiveUserService {
    
    public Future<User> findUserById(String id) {
        return vertx.executeBlocking(promise -> {
            // Simple, focused operation
            User user = repository.findById(id);
            promise.complete(user);
        });
    }
}
```

### Functional Error Handling
```java
public Future<Result> processData(Data input) {
    return validateInput(input)
        .compose(this::transformData)
        .compose(this::persistData)
        .recover(this::handleError);
}
```

## Best Practices

- Use CompositeFuture for parallel operations
- Implement proper error propagation in reactive chains
- Keep reactive handlers stateless
- Use Vert.x codegen for type-safe service proxies
- Implement circuit breaker patterns for external service calls
- Use reactive database drivers (R2DBC) when possible

## Development Methodology

### Test-Driven Development (TDD)

- **Always follow TDD approach**: Write tests first, then implement code
- **Red-Green-Refactor cycle**: Write failing test → Make it pass → Refactor
- **100% code coverage requirement**: All code must have complete test coverage
- Tests must be written before any production code implementation

## Testing Guidelines

- Use Vert.x Unit for testing reactive code
- Test reactive flows with TestContext
- Mock external dependencies using Vert.x mock services
- Keep tests simple and focused on single responsibilities
- Achieve and maintain 100% code coverage across all modules
- Write comprehensive unit tests for all business logic
- Include integration tests for reactive flows and external dependencies
- Use JaCoCo or similar tools to verify coverage metrics