# Spring Boot Starter for Spring Data FalkorDB

This starter provides auto-configuration for Spring Data FalkorDB in Spring Boot applications.
It brings in `spring-data-falkordb` and JFalkorDB transitively, so the starter is the
only FalkorDB dependency needed in a Spring Boot application.

## Quick Start

### 1. Add Dependency

**Maven:**
```xml
<dependency>
    <groupId>com.falkordb</groupId>
    <artifactId>spring-boot-starter-data-falkordb</artifactId>
    <version>1.2.0</version>
</dependency>
```

**Gradle:**
```gradle
implementation 'com.falkordb:spring-boot-starter-data-falkordb:1.2.0'
```

### 2. Configure Application Properties

Add the following to your `application.properties` or `application.yml`:

**application.properties:**
```properties
spring.data.falkordb.uri=falkordb://localhost:6379
spring.data.falkordb.database=my-graph-db
```

**application.yml:**
```yaml
spring:
  data:
    falkordb:
      uri: falkordb://localhost:6379
      database: my-graph-db
```

#### Authenticated connection

If your FalkorDB endpoint requires authentication, either include credentials in the URI or set dedicated properties. Each property overrides only its matching URI field (username and password are independent). Password-only setups (Redis/FalkorDB `requirepass`) use ACL user `default`:

```properties
# Option A: credentials in the URI
spring.data.falkordb.uri=falkordb://username:password@localhost:6379
spring.data.falkordb.database=my-graph-db

# Option B: dedicated properties
spring.data.falkordb.uri=falkordb://localhost:6379
spring.data.falkordb.username=username
spring.data.falkordb.password=password
spring.data.falkordb.database=my-graph-db

# Option C: password only (ACL user "default")
spring.data.falkordb.uri=falkordb://localhost:6379
spring.data.falkordb.password=password
spring.data.falkordb.database=my-graph-db
```

You can also use the `redis://` scheme in the URI.

Percent-encode special characters in URI credentials (for example, `@` as `%40` and `/` as `%2F`). Use an ACL username without `:` when embedding credentials in the URI: the starter treats the first colon as the separator.

Do not hardcode real credentials in `application.properties` or commit them to source control. Supply the connection URI through an environment variable or your secrets manager:

```properties
spring.data.falkordb.uri=${FALKORDB_URI}
spring.data.falkordb.database=${FALKORDB_DATABASE}
```

### 3. Create Entity

```java
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.falkordb.core.schema.GeneratedValue;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.core.schema.Relationship;

@Node
public class Person {
    @Id @GeneratedValue
    private Long id;
    
    private String name;
    private int age;
    
    @Relationship(type = "KNOWS")
    private List<Person> friends;
    
    // getters and setters
}
```

### 4. Create Repository

```java
public interface PersonRepository extends FalkorDBRepository<Person, Long> {
    List<Person> findByName(String name);
    List<Person> findByAgeGreaterThan(int age);
}
```

### 5. Use in Your Application

```java
@SpringBootApplication  // Repositories are auto-enabled by the starter!
public class MyApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}

@RestController
public class PersonController {
    
    @Autowired
    private PersonRepository personRepository;
    
    @GetMapping("/persons")
    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }
    
    @PostMapping("/persons")
    public Person createPerson(@RequestBody Person person) {
        return personRepository.save(person);
    }
}
```

## Configuration Properties

| Property | Description | Default |
|----------|-------------|---------|
| `spring.data.falkordb.uri` | FalkorDB server URI (`falkordb://`, `redis://`, or scheme-less `host:port`) | `falkordb://localhost:6379` |
| `spring.data.falkordb.database` | Database/graph name **(required for client/template beans)** | - |
| `spring.data.falkordb.username` | Optional ACL username (overrides username in URI when set) | - |
| `spring.data.falkordb.password` | Optional password | - |
| `spring.data.falkordb.repositories.enabled` | Enable/disable repository auto-configuration | `true` |

Without `spring.data.falkordb.database`, auto-configuration fails fast when creating `FalkorDBClient` (Bean Validation is not required). Reactive repositories are **not** supported (blocking JFalkorDB transport).

## RBAC / Security (Optional)

Enable security-aware repositories and RBAC integration:

```properties
spring.data.falkordb.security.enabled=true
```

When enabled, repositories are created using `SecureFalkorDBRepository` and will enforce `@Secured` / `@RowLevelSecurity` metadata.

### Scoped context

For non-web usage (tests, batch jobs), you can set the current `FalkorSecurityContext` using a try-with-resources scope:

```java
try (var scope = FalkorSecurityContextHolder.withContext(ctx)) {
    // any repository calls here use ctx
}
```

### Impersonation (admin-only)

The starter exposes a `FalkorDBSecuritySession` bean that can load a user context from the graph and optionally impersonate:

```java
@Autowired FalkorDBSecuritySession session;

try (var scope = session.impersonate("alice")) {
    // runs as alice
}
```

Impersonation requires the current thread context to contain the configured admin role (default: `admin`).

> **Note:** The `@EnableFalkorDBRepositories` annotation is **optional**. Repositories are automatically
> enabled by the starter. Use `spring.data.falkordb.repositories.enabled=false` to disable them.

## Health Check

If you have Spring Boot Actuator in your classpath, a health indicator for FalkorDB is automatically configured.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Check health at: `http://localhost:8080/actuator/health`

## Advanced Usage

### Custom Configuration

You can override any auto-configured bean:

```java
@Configuration
public class CustomFalkorDBConfig {
    
    @Bean
    public FalkorDBClient falkorDBClient(Driver driver) {
        // Custom configuration
        return new DefaultFalkorDBClient(driver, "my-custom-database");
    }
    
    @Bean
    public FalkorDBTemplate falkorDBTemplate(FalkorDBClient client,
                                           FalkorDBMappingContext mappingContext) {
        // Custom template configuration
        DefaultFalkorDBEntityConverter converter = new DefaultFalkorDBEntityConverter(
            mappingContext, new EntityInstantiators(), client);
        return new FalkorDBTemplate(client, mappingContext, converter);
    }
}
```

## Examples

See the [Spring Boot installation sample](../examples/spring-boot).

## License

Apache License 2.0
