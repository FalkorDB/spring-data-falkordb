# Spring Data FalkorDB

[![Build & Test](https://github.com/FalkorDB/spring-data-falkordb/actions/workflows/build.yml/badge.svg)](https://github.com/FalkorDB/spring-data-falkordb/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.falkordb/spring-data-falkordb.svg)](https://central.sonatype.com/artifact/com.falkordb/spring-data-falkordb)
[![License](https://img.shields.io/badge/License-Apache%202.0-green.svg)](https://www.apache.org/licenses/LICENSE-2.0)
[![Java Version](https://img.shields.io/badge/Java-17+-brightgreen.svg)](https://openjdk.java.net/projects/jdk/17/)
[![FalkorDB](https://img.shields.io/badge/FalkorDB-Compatible-red.svg)](https://falkordb.com)

> **Object-Graph-Mapping for FalkorDB using Spring Data patterns**

Spring Data FalkorDB provides JPA-style object-graph mapping for [FalkorDB](https://falkordb.com), the world's fastest graph database. This library enables developers to use familiar Spring Data patterns and annotations to work with graph databases, making it easy to build high-performance graph-based applications.

## 🚀 Key Features

- **🏷️ JPA-style Annotations**: Use familiar `@Node`, `@Relationship`, `@Id`, `@Property` annotations
- **🔧 Repository Abstractions**: Implement `FalkorDBRepository<T, ID>` for automatic CRUD operations
- **🔍 Derived Query Methods**: Full support for Spring Data query methods like `findByName`, `findByAgeGreaterThan`, etc.
- **📝 Custom Queries**: Write Cypher queries with `@Query` annotation and named parameters
- **⚙️ Auto-Configuration**: Enable repositories with `@EnableFalkorDBRepositories`
- **🔗 Object-Graph Mapping**: Automatic conversion between Java objects and FalkorDB graph structures
- **⚡ High Performance**: Leverages FalkorDB's speed with the official JFalkorDB Java client
- **🌐 RESP Protocol**: Uses the reliable RESP protocol for communication
- **🔐 RBAC (Experimental)**: Optional security-aware repositories with `@Secured` and row-level filtering

## 📦 Installation

### Spring Boot (Recommended)

For Spring Boot 3.x applications, use the Spring Boot Starter for automatic configuration:

Starting with `1.0.9`, the Spring Boot starter and core library are released together to Maven Central. Use the stable `1.x` line for Spring Boot 3.5 and Spring Data 3.5 rather than the historical `8.0.0-RC*` prereleases.

> **Upgrading to 1.1.0:** `FalkorDBTemplate#queryForObject` now throws `IncorrectResultSizeDataAccessException` when a query returns more than one record. This also affects single-entity repository methods that use `queryForObject`. Single-result scalar and `Map` methods declared with `@Query` still use the first row. Sort properties passed via `Sort`/`Pageable` are now escaped as identifiers, so values such as `Sort.by("toLower(n.name)")` are treated as property names, not Cypher expressions.

> **Upgrading to 1.2.0:** A bug fix changes how returned nodes are mapped to entities: assigned `@Id` properties are no longer populated from a returned node's internal graph ID or a separate `nodeId` column. For assigned IDs, return the actual property under its mapped name; for the graph ID, mark a `Long`/`long` property with both `@Id` and `@GeneratedValue`, and return the node or `id(n) AS nodeId`. When a query returns multiple nodes, entity mapping uses the node returned as `n` before checking labels. If no node is returned as `n`, mapping requires a unique match for the entity's primary label; otherwise it throws `MappingException`. Alias the intended node explicitly if needed (for example, `RETURN u AS n, r, s`). Class-based DTO projections can now map returned nodes and node collections, including immutable constructor-based DTOs.

#### Maven

```xml
<dependency>
    <groupId>com.falkordb</groupId>
    <artifactId>spring-boot-starter-data-falkordb</artifactId>
    <version>1.2.0</version>
</dependency>
```

#### Gradle

```gradle
dependencies {
    implementation 'com.falkordb:spring-boot-starter-data-falkordb:1.2.0'
}
```

Then configure your connection in `application.properties` or `application.yml`:

```properties
spring.data.falkordb.uri=falkordb://localhost:6379
spring.data.falkordb.database=social
```

Or in `application.yml`:

```yaml
spring:
  data:
    falkordb:
      uri: falkordb://localhost:6379
      database: social
```

#### Authenticated connection

If your FalkorDB endpoint requires authentication (ACL username + password), include credentials in the URI:

```properties
spring.data.falkordb.uri=falkordb://username:password@localhost:6379
spring.data.falkordb.database=social
```

You can also use the `redis://` scheme:

```properties
spring.data.falkordb.uri=redis://username:password@localhost:6379
spring.data.falkordb.database=social
```

Percent-encode special characters in the credentials (for example, `@` as `%40` and `/` as `%2F`). Use an ACL username without `:`: the starter treats the first colon as the separator even if it was percent-encoded.

Do not hardcode real credentials in `application.properties` or commit them to source control. Supply the connection URI through an environment variable or your secrets manager:

```properties
spring.data.falkordb.uri=${FALKORDB_URI}
spring.data.falkordb.database=${FALKORDB_DATABASE}
```

With the starter, all beans are auto-configured, and you can start using repositories immediately!

### Standalone Spring (Manual Configuration)

For non-Boot Spring applications, add the core library:

#### Maven

```xml
<dependency>
    <groupId>com.falkordb</groupId>
    <artifactId>spring-data-falkordb</artifactId>
    <version>1.2.0</version>
</dependency>
```

#### Gradle

```gradle
dependencies {
    implementation 'com.falkordb:spring-data-falkordb:1.2.0'
}
```

The core library brings JFalkorDB transitively, so a separate JFalkorDB dependency is not needed. A runnable Spring Boot installation sample is available in [`examples/spring-boot`](examples/spring-boot).

## 🔐 RBAC / Security (Experimental)

Spring Data FalkorDB includes an *optional* RBAC layer intended for applications that want **repository-level authorization**.

It provides:
- **Action checks** for CRUD operations (`READ`, `WRITE`, `CREATE`, `DELETE`) based on the current `FalkorSecurityContext`
- **Entity-level metadata** via `@Secured` (role allowlists per action)
- Optional **field masking / write protection** via `denyReadProperties` / `denyWriteProperties`
- Optional **row-level security** via `@RowLevelSecurity(filter = ...)`

### Enable (Spring Boot starter)

```properties
spring.data.falkordb.security.enabled=true
```

When enabled in Spring Boot, repositories are created using `SecureFalkorDBRepository` and will enforce `@Secured` / `@RowLevelSecurity` metadata.

### Example entity metadata

```java
@Node("Document")
@Secured(
    read = {"reader", "admin"},
    write = {"editor", "admin"},
    create = {"editor", "admin"},
    delete = {"admin"},
    denyReadProperties = {
        @DenyProperty(property = "internalNotes", forRoles = {"reader"})
    }
)
@RowLevelSecurity(filter = "owner == principal.username")
public class Document {
    private String owner;
    private String internalNotes;
}
```

### Scoped context (non-web usage)

```java
try (var scope = FalkorSecurityContextHolder.withContext(ctx)) {
    // repository calls here are authorized using ctx
}
```

### Loading a context from the graph + admin impersonation

The starter exposes a `FalkorDBSecuritySession` bean for loading contexts from the RBAC graph and admin-only impersonation.

### Query-time row-level security (opt-in)

By default, row-level security is enforced conservatively in repositories (filtering returned entities and failing closed when the principal data is missing).

For additional hardening (especially for `count(...)` / `exists(...)` style queries), you can opt into query rewriting:

```properties
spring.data.falkordb.security.query-rewrite-enabled=true
```

Notes / limitations (intentionally conservative):
- Only applies when a **domain type** is known (e.g. `FalkorDBTemplate.query(..., Class<T>)`, `queryForObject(..., Class<T>)`, `count(Class<T>)`, `existsById(..., Class<T>)`).
- It does **not** apply to `FalkorDBTemplate.query(..., resultMapper)` since no domain type is provided.
- The rewriter only injects predicates into simple `MATCH ... RETURN ...` / `MATCH ... DELETE ...` queries that use the `n` alias.

For more configuration details and examples, see `spring-boot-starter-data-falkordb/README.md`.

## 🏃 Quick Start

### 1. Entity Mapping

Define your graph entities using Spring Data annotations:

```java
@Node(labels = {"Person", "Individual"})
public class Person {

    @Id
    @GeneratedValue
    private Long id;

    @Property("full_name")  // Maps to "full_name" property in FalkorDB
    private String name;

    private String email;
    private int age;

    @Relationship(type = "KNOWS", direction = Relationship.Direction.OUTGOING)
    private List<Person> friends;

    @Relationship(type = "WORKS_FOR", direction = Relationship.Direction.OUTGOING)
    private Company company;

    // Constructors, getters, and setters...
}

@Node("Company")
public class Company {

    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private String industry;

    @Property("employee_count")
    private int employeeCount;

    @Relationship(type = "EMPLOYS", direction = Relationship.Direction.INCOMING)
    private List<Person> employees;

    // Constructors, getters, and setters...
}
```

### 2. Repository Interface

Create repository interfaces extending `FalkorDBRepository`:

```java
public interface PersonRepository extends FalkorDBRepository<Person, Long> {

    // Derived query methods (automatically implemented)
    Optional<Person> findByName(String name);
    List<Person> findByAgeGreaterThan(int age);
    List<Person> findByEmail(String email);
    List<Person> findByNameAndAgeGreaterThan(String name, int age);
    List<Person> findByNameOrEmail(String name, String email);
    Page<Person> findByAgeGreaterThan(int age, Pageable pageable);

    // Count and existence queries
    long countByAge(int age);
    boolean existsByEmail(String email);

    // Custom Cypher queries with named parameters
    @Query("MATCH (p:Person)-[:KNOWS]->(f:Person) WHERE p.name = $name RETURN f")
    List<Person> findFriends(@Param("name") String name);

    @Query("MATCH (p:Person) WHERE p.age > $minAge AND p.age < $maxAge RETURN p")
    List<Person> findByAgeRange(@Param("minAge") int minAge, @Param("maxAge") int maxAge);
}
```

### 3. Configuration

#### Spring Boot (Auto-Configuration)

With the Spring Boot Starter, no configuration class is needed! Just set your properties:

```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

> **Note:** The `@EnableFalkorDBRepositories` annotation is **optional** when using the Spring Boot Starter.
> Repositories are automatically enabled by default. You can disable them by setting:
> ```properties
> spring.data.falkordb.repositories.enabled=false
> ```

#### Standalone Spring (Manual Configuration)

For non-Boot applications, configure beans manually:

```java
@Configuration
@EnableFalkorDBRepositories
public class FalkorDBConfig {

    @Bean
    public Driver falkorDBDriver() {
        return new DriverImpl("localhost", 6379);
    }

    @Bean
    public FalkorDBClient falkorDBClient(Driver driver) {
        return new DefaultFalkorDBClient(driver, "social");
    }

    @Bean
    public FalkorDBMappingContext falkorDBMappingContext() {
        return new DefaultFalkorDBMappingContext();
    }

    @Bean
    public FalkorDBTemplate falkorDBTemplate(FalkorDBClient client,
                                           FalkorDBMappingContext mappingContext) {
        DefaultFalkorDBEntityConverter converter = new DefaultFalkorDBEntityConverter(
            mappingContext, new EntityInstantiators(), client);
        return new FalkorDBTemplate(client, mappingContext, converter);
    }
}
```

### 4. Service Usage

Use repositories and templates in your service classes:

```java
@Service
@Transactional
public class PersonService {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private FalkorDBTemplate falkorDBTemplate;

    public Person createPerson(String name, String email) {
        Person person = new Person(name, email);
        return personRepository.save(person);
    }

    public List<Person> findYoungAdults() {
        return personRepository.findByAgeBetween(18, 30);
    }

    public List<Person> findConnectedPeople(int minAge) {
        String cypher = """
            MATCH (p:Person)-[:KNOWS]-(friend:Person)
            WHERE p.age > $minAge
            RETURN p, friend
        """;
        Map<String, Object> params = Collections.singletonMap("minAge", minAge);
        return falkorDBTemplate.query(cypher, params, Person.class);
    }
}
```

## 📝 Supported Annotations

### @Node
Marks a class as a graph node entity:

```java
@Node("Person")                          // Single label
@Node(labels = {"Person", "Individual"}) // Multiple labels
@Node(primaryLabel = "Person")           // Explicit primary label
```

### @Id
Marks the entity identifier:

```java
@Id
private String customId;  // Assigned ID

@Id
@GeneratedValue
private Long id;  // FalkorDB internal ID

@Id
@GeneratedValue(UUIDStringGenerator.class)
private String uuid;  // Custom generator
```

### @Property
Maps fields to graph properties:

```java
@Property("full_name")
private String name;  // Maps to "full_name" property

private String email;  // Maps to "email" property (default)
```

### @Interned
Marks string properties as low-cardinality, applying FalkorDB's `intern()` function to optimize storage:

```java
@Interned
private String status;  // Uses intern() - ideal for limited values like "ACTIVE", "INACTIVE"

@Interned
private String country;  // Uses intern() - ideal for country codes "US", "UK", "CA"

@Interned
private String category;  // Uses intern() - ideal for categories like "SPORTS", "NEWS"
```

The `@Interned` annotation is useful for string properties that have a limited set of possible values (low cardinality). When a property is marked with `@Interned`, FalkorDB's `intern()` function is automatically applied when writing to the database, which keeps only a single copy of frequently repeated string values, optimizing storage and query performance.

**Use cases:**
- Status codes (ACTIVE, INACTIVE, PENDING)
- Country/region codes
- Categories and types
- Enum-like string values
- Any string with a limited vocabulary

### @Relationship
Maps relationships between entities:

```java
@Relationship(type = "KNOWS", direction = Relationship.Direction.OUTGOING)
private List<Person> friends;

@Relationship(type = "WORKS_FOR", direction = Relationship.Direction.OUTGOING)
private Company company;

@Relationship(type = "EMPLOYS", direction = Relationship.Direction.INCOMING)
private List<Person> employees;
```

## ✨ Enum Support

Spring Data FalkorDB provides **automatic bidirectional conversion** for Java enum types, offering full compatibility with Spring Data Neo4j's enum handling.

### How It Works

**Writing (Enum → String):** When saving an entity to FalkorDB, enum values are automatically converted to their string representation using `enum.name()`:
```java
JobType.FULL_TIME → stored as "FULL_TIME"
```

**Reading (String → Enum):** When reading from FalkorDB, stored strings are automatically converted back to enum instances using `Enum.valueOf()`:
```java
"FULL_TIME" from database → JobType.FULL_TIME
```

### Entity Definition

Simply use enum types directly in your entities - no special annotations required:

```java
public enum JobType {
    FULL_TIME, PART_TIME, CONTRACT, INTERN, FREELANCE
}

public enum EmploymentStatus {
    ACTIVE, ON_LEAVE, TERMINATED, RETIRED
}

@Node("User")
public class User {
    @Id @GeneratedValue
    private Long id;
    
    private String name;
    
    @NotNull
    private JobType jobType;  // Java uses enum type
    
    private EmploymentStatus status;
}
```

### Repository Queries with Enums

Enum parameters work seamlessly in both derived queries and custom `@Query` methods:

```java
public interface UserRepository extends FalkorDBRepository<User, Long> {
    // Derived query methods
    List<User> findByJobType(JobType jobType);
    List<User> findByJobTypeAndStatus(JobType jobType, EmploymentStatus status);
    List<User> findByJobTypeIn(Collection<JobType> jobTypes);
    long countByJobType(JobType jobType);
    boolean existsByStatus(EmploymentStatus status);
    
    // Custom @Query methods
    @Query("MATCH (u:User) WHERE u.jobType = $type RETURN u")
    List<User> findByJobTypeCustom(@Param("type") JobType jobType);
    
    @Query("MATCH (u:User) WHERE u.jobType IN $types RETURN u")
    List<User> findByMultipleTypes(@Param("types") List<JobType> types);
}
```

### Usage Example

```java
@Service
public class UserService {
    @Autowired
    private UserRepository repository;
    
    public void example() {
        // Create and save with enums
        User user = new User();
        user.setName("John Doe");
        user.setJobType(JobType.FULL_TIME);  // Type-safe enum
        user.setStatus(EmploymentStatus.ACTIVE);
        repository.save(user);
        
        // Query with enum parameters
        List<User> fullTime = repository.findByJobType(JobType.FULL_TIME);
        List<User> employees = repository.findByJobTypeIn(
            Arrays.asList(JobType.FULL_TIME, JobType.PART_TIME)
        );
    }
}
```

### Best Practices

- ✅ **Use enums** for fixed sets of values (statuses, types, categories)
- ✅ **Type safety**: Full compile-time checking and IDE autocomplete
- ✅ **Neo4j compatible**: Works identically to Spring Data Neo4j
- ⚠️ **Avoid `@Interned` with enums**: Enums are already stored efficiently
- 💡 **Use `@Interned` for enum-like strings**: When enums aren't suitable (dynamic values, legacy data)

For complete examples, see `Employee` entity and `EnumUsageExample` in the test suite.

## 🔍 Repository Query Methods

Spring Data FalkorDB supports two types of queries:

### 1. Derived Query Methods (Automatically Implemented)

Define methods following Spring Data naming conventions, and the implementation is generated automatically:

#### Query Keywords

- **`findBy...`**: Find entities matching criteria
- **`countBy...`**: Count entities matching criteria
- **`existsBy...`**: Check if entities exist matching criteria
- **`deleteBy...`**: Delete entities matching criteria
- **`findFirstBy...`** / **`findTopNBy...`**: Limit results

#### Supported Comparison Operations

```java
// Equality
findByName(String name)
findByNameNot(String name)

// Comparison
findByAgeGreaterThan(int age)
findByAgeGreaterThanEqual(int age)
findByAgeLessThan(int age)
findByAgeLessThanEqual(int age)

// String operations
findByNameContaining(String substring)      // *substring*
findByNameStartingWith(String prefix)       // prefix*
findByNameEndingWith(String suffix)         // *suffix
findByNameLike(String pattern)              // Custom pattern
findByNameNotContaining(String substring)

// Null checks
findByEmailIsNull()
findByEmailIsNotNull()

// Boolean
findByActiveTrue()
findByActiveFalse()

// Collections
findByAgeIn(Collection<Integer> ages)
findByAgeNotIn(Collection<Integer> ages)

// Logical operations
findByNameAndAge(String name, int age)      // AND condition
findByNameOrEmail(String name, String email) // OR condition

// Sorting and pagination
findByAgeGreaterThan(int age, Sort sort)
findByAgeGreaterThan(int age, Pageable pageable)

// Limiting results
findFirstByOrderByCreatedAtDesc()
findTop10ByOrderByAgeDesc()
```

### 2. Custom Cypher Queries with @Query

Write custom Cypher queries for complex operations:

```java
public interface PersonRepository extends FalkorDBRepository<Person, Long> {

    // Using named parameters
    @Query("MATCH (p:Person)-[:KNOWS]->(f:Person) "
         + "WHERE p.name = $name RETURN f")
    List<Person> findFriends(@Param("name") String name);

    // Using indexed parameters
    @Query("MATCH (p:Person) WHERE p.age > $0 RETURN p")
    List<Person> findOlderThan(int age);

    // Count query
    @Query(value = "MATCH (p:Person)-[:WORKS_FOR]->(c:Company) "
                 + "WHERE c.name = $company RETURN count(p)",
           count = true)
    long countEmployees(@Param("company") String company);

    // Exists query
    @Query(value = "MATCH (p:Person {email: $email}) RETURN count(p) > 0",
           exists = true)
    boolean emailExists(@Param("email") String email);

    // Write query (creates/updates data)
    @Query(value = "MATCH (p:Person {id: $id}) "
                 + "SET p.lastLogin = $time",
           write = true)
    void updateLastLogin(@Param("id") Long id, @Param("time") LocalDateTime time);
}
```

Custom queries can return a class-based DTO. Alias each returned column to the
matching DTO property; for example, `RETURN s AS skill, collect(f) AS fields`
maps a node to `skill` and a collection of nodes to `fields`.

When mapping an entity from a custom query, returning the node itself lets
FalkorDB resolve its internal ID for relationship loading. If a row contains
multiple nodes, mapping uses the unique match for the entity's primary label.
Use `AS n` to identify the intended node when there is no unique match. When
returning only individual properties, use `id(n) AS nodeId` for the internal ID
and return any application-assigned `@Id` property separately. Declare
graph-generated `Long` IDs with both `@Id` and `@GeneratedValue`. The legacy
`id(n) AS id` alias still works for such IDs in flattened results, but prefer
`nodeId` to distinguish graph identity from an assigned `id` property.

### Query Method Examples

```java
// Simple equality
List<Person> people = repository.findByName("John");

// Comparison
List<Person> adults = repository.findByAgeGreaterThanEqual(18);

// String matching
List<Person> smiths = repository.findByNameEndingWith("Smith");

// Logical AND/OR
List<Person> results = repository.findByNameAndAgeGreaterThan("John", 25);
List<Person> results = repository.findByNameOrEmail("John", "john@example.com");

// Null checks
List<Person> noEmail = repository.findByEmailIsNull();

// Collections
List<Person> youngPeople = repository.findByAgeIn(Arrays.asList(18, 19, 20));

// Counting and existence
long count = repository.countByAge(25);
boolean exists = repository.existsByEmail("test@example.com");

// Sorting
List<Person> sorted = repository.findByAgeGreaterThan(20, Sort.by("name").ascending());

// Pagination
Page<Person> page = repository.findByAgeGreaterThan(18, PageRequest.of(0, 10));

// Limiting
Optional<Person> youngest = repository.findFirstByOrderByAgeAsc();
List<Person> oldest = repository.findTop5ByOrderByAgeDesc();

// Delete
repository.deleteByAge(0); // Delete all with age = 0
```

## 🧪 Twitter Integration Test

This library includes a comprehensive Twitter-like integration test that demonstrates real-world usage patterns. The test creates a social graph with users, tweets, follows, and hashtags.

### Running the Twitter Test

#### Prerequisites

1. **FalkorDB Server**: Ensure FalkorDB is running on `localhost:6379`
2. **Java 17+**: Make sure Java 17 or later is installed
3. **Maven**: Required for building and running

#### Start FalkorDB

Choose one of these options:

```bash
# Option 1: Docker (Recommended)
docker run -p 6379:6379 falkordb/falkordb:latest

# Option 2: Native installation
falkordb-server --port 6379

# Option 3: Redis with FalkorDB module
redis-server --port 6379 --loadmodule /path/to/falkordb.so
```

#### Run the Test

```bash
# Clean and compile project
mvn clean compile test-compile -Dcheckstyle.skip=true

# Run specific Twitter integration test
mvn test -Dtest=FalkorDBTwitterIntegrationTests -Dcheckstyle.skip=true

# Run all integration tests
mvn test -Dcheckstyle.skip=true
```

### What the Test Demonstrates

The Twitter integration test (`FalkorDBTwitterIntegrationTests.java`) showcases the following features with complete entity definitions:

#### 🎭 Entity Types

##### TwitterUser Entity
Users with profiles, follower counts, verification status, and bio information:

```java
@Node(labels = { "User", "TwitterUser" })
public class TwitterUser {
    @Id @GeneratedValue
    private Long id;

    @Property("username") private String username;
    @Property("display_name") private String displayName;
    @Property("email") private String email;
    @Property("bio") private String bio;
    @Property("follower_count") private Integer followerCount;
    @Property("following_count") private Integer followingCount;
    @Property("tweet_count") private Integer tweetCount;
    @Property("verified") private Boolean verified;
    @Property("created_at") private LocalDateTime createdAt;
    @Property("location") private String location;

    // Relationships
    @Relationship(value = "FOLLOWS", direction = OUTGOING)
    private List<TwitterUser> following;
    @Relationship(value = "FOLLOWS", direction = INCOMING)
    private List<TwitterUser> followers;
    @Relationship(value = "POSTED", direction = OUTGOING)
    private List<Tweet> tweets;
    @Relationship(value = "LIKED", direction = OUTGOING)
    private List<Tweet> likedTweets;
    @Relationship(value = "RETWEETED", direction = OUTGOING)
    private List<Tweet> retweetedTweets;
}
```

##### Tweet Entity
Complete tweet entities with content, metadata, engagement counts, and reply/retweet flags:

```java
@Node(labels = { "Tweet" })
public class Tweet {
    @Id @GeneratedValue
    private Long id;

    @Property("text") private String text;
    @Property("created_at") private LocalDateTime createdAt;
    @Property("like_count") private Integer likeCount;
    @Property("retweet_count") private Integer retweetCount;
    @Property("reply_count") private Integer replyCount;
    @Property("is_retweet") private Boolean isRetweet;
    @Property("is_reply") private Boolean isReply;

    // Relationships
    @Relationship(value = "POSTED", direction = INCOMING)
    private TwitterUser author;
    @Relationship(value = "LIKED", direction = INCOMING)
    private List<TwitterUser> likedBy;
    @Relationship(value = "RETWEETED", direction = INCOMING)
    private List<TwitterUser> retweetedBy;
    @Relationship(value = "MENTIONS", direction = OUTGOING)
    private List<TwitterUser> mentions;
    @Relationship(value = "REPLIES_TO", direction = OUTGOING)
    private Tweet replyToTweet;
    @Relationship(value = "REPLIES_TO", direction = INCOMING)
    private List<Tweet> replies;
    @Relationship(value = "RETWEET_OF", direction = OUTGOING)
    private Tweet originalTweet;
    @Relationship(value = "HAS_HASHTAG", direction = OUTGOING)
    private List<Hashtag> hashtags;
}
```

##### Hashtag Entity
Hashtag entities with usage tracking and tweet associations:

```java
@Node(labels = { "Hashtag" })
public class Hashtag {
    @Id @GeneratedValue
    private Long id;

    @Property("tag") private String tag;
    @Property("usage_count") private Integer usageCount;

    // Relationships
    @Relationship(value = "HAS_HASHTAG", direction = INCOMING)
    private List<Tweet> tweets;
}
```

##### TwitterUserRepository Interface
Repository interface demonstrating Spring Data query method patterns:

```java
public interface TwitterUserRepository extends FalkorDBRepository<TwitterUser, Long> {
    // Derived query methods
    Optional<TwitterUser> findByUsername(String username);
    List<TwitterUser> findByDisplayNameContaining(String displayName);
    List<TwitterUser> findByVerified(Boolean verified);
    List<TwitterUser> findByFollowerCountGreaterThan(Integer followerCount);
    List<TwitterUser> findByLocationContaining(String location);

    // Custom query methods can be added with @Query annotation
    // @Query("MATCH (u:User)-[:FOLLOWS]->(f:User) WHERE u.username = $username RETURN f")
    // List<TwitterUser> findFollowing(@Param("username") String username);
}
```

#### 🔗 Relationship Types
- **`FOLLOWS`**: User following relationships (✅ **Fully Implemented**)
- **`POSTED`**: Users posting tweets (✅ **Entity Defined**, demonstrated via raw Cypher)
- **`LIKED`**: Users liking tweets (✅ **Entity Defined**)
- **`RETWEETED`**: Users retweeting content (✅ **Entity Defined**)
- **`MENTIONS`**: Tweets mentioning users (✅ **Entity Defined**)
- **`HAS_HASHTAG`**: Tweets containing hashtags (✅ **Entity Defined**)
- **`REPLIES_TO`**: Tweet reply threads (✅ **Entity Defined**)
- **`RETWEET_OF`**: Original tweet relationships (✅ **Entity Defined**)

#### 📊 Test Scenarios

1. **`testConnectionAndBasicOperations()`**
   - Connect to FalkorDB instance
   - Create and save TwitterUser entities
   - Retrieve entities by ID
   - Verify basic CRUD operations

2. **`testTwitterGraphCreationAndTraversal()`**
   - Create influential users (elonmusk, billgates, oprah)
   - Set up verified profiles with follower counts
   - Create tweets with hashtags via raw Cypher
   - Create follow relationships and test traversal queries

3. **`testRelationshipTraversal()`**
   - Create test users (alice, bob, charlie)
   - Create FOLLOWS relationships via raw Cypher
   - Test relationship queries: who follows whom, mutual connections
   - Navigate complex relationship paths

4. **`testComplexQueries()`**
   - Create sample tweets with hashtags and mentions
   - Test analytics queries: count users, tweets, relationships
   - Find most followed users and verified accounts
   - Demonstrate graph structure analysis

### Sample Test Output

```bash
$ mvn test -Dtest=FalkorDBTwitterIntegrationTests -Dcheckstyle.skip=true

[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running org.springframework.data.falkordb.integration.FalkorDBTwitterIntegrationTests
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.339 s
[INFO]
[INFO] Results:
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
[INFO] Total time: 5.066 s
```

### Actual Graph Data Created

After running the test, you can verify the created data:

```bash
$ redis-cli -p 6379 GRAPH.QUERY TWITTER 'MATCH (u:User) RETURN u.username, u.display_name, u.follower_count'
1) 1) "u.username"
   2) "u.display_name"
   3) "u.follower_count"
2) 1) 1) "charlie"
      2) "Charlie Brown"
      3) (integer) 0
   2) 1) "bob"
      2) "Bob Smith"
      3) (integer) 0
   3) 1) "alice"
      2) "Alice Johnson"
      3) (integer) 0

$ redis-cli -p 6379 GRAPH.QUERY TWITTER 'MATCH (u1:User)-[:FOLLOWS]->(u2:User) RETURN u1.username, u2.username'
1) 1) "u1.username"
   2) "u2.username"
2) 1) 1) "bob"
      2) "charlie"
   2) 1) "alice"
      2) "charlie"
   3) 1) "alice"
      2) "bob"
```

### Test Results Summary

✅ **What Works:**
- **FalkorDB Connection**: Successfully connects to FalkorDB instance
- **Entity Persistence**: Saves and retrieves TwitterUser entities
- **Basic Operations**: Create, read operations work correctly
- **Relationship Creation**: FOLLOWS relationships created via raw Cypher
- **Graph Queries**: Complex graph traversal queries execute successfully
- **Spring Data Integration**: Full integration with Spring Data patterns
- **Performance**: Sub-second test execution, millisecond query responses

📊 **Test Statistics:**
- **Total Tests**: 4 (all passing)
- **Execution Time**: ~0.3 seconds
- **Graph Nodes Created**: 3 User entities
- **Relationships Created**: 3 FOLLOWS relationships
- **Query Performance**: < 1ms response time

### Inspecting the Graph

After running the test, explore the created graph using Redis CLI:

```bash
redis-cli -p 6379
```

#### Useful Queries

```cypher
# View all nodes
GRAPH.QUERY TWITTER 'MATCH (n) RETURN n LIMIT 10'

# View all users with details
GRAPH.QUERY TWITTER 'MATCH (u:User) RETURN u.username, u.display_name, u.follower_count'

# View follow relationships
GRAPH.QUERY TWITTER 'MATCH (u1:User)-[:FOLLOWS]->(u2:User) RETURN u1.username, u2.username'

# View tweets with authors
GRAPH.QUERY TWITTER 'MATCH (u:User)-[:POSTED]->(t:Tweet) RETURN u.username, t.text'

# Find verified users by follower count
GRAPH.QUERY TWITTER 'MATCH (u:User) WHERE u.verified = true RETURN u.username, u.follower_count ORDER BY u.follower_count DESC'

# Analytics: Count nodes by type
GRAPH.QUERY TWITTER 'MATCH (u:User) RETURN "Users" as type, count(u) as count UNION MATCH (t:Tweet) RETURN "Tweets" as type, count(t) as count'

# Clear the graph (if needed)
GRAPH.QUERY TWITTER 'MATCH (n) DETACH DELETE n'

# Verify FalkorDB is working
GRAPH.QUERY test "RETURN 'Hello FalkorDB' as greeting"
```

### Quick Verification

To verify everything is working correctly:

1. **Check FalkorDB Connection**:
   ```bash
   redis-cli -p 6379 ping  # Should return PONG
   ```

2. **Verify Graph Capabilities**:
   ```bash
   redis-cli -p 6379 GRAPH.QUERY test "RETURN 'FalkorDB Working!' as status"
   ```

3. **Run Integration Tests**:
   ```bash
   mvn test -Dtest=FalkorDBTwitterIntegrationTests -Dcheckstyle.skip=true
   # Should show: Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
   ```

## 🚧 Implementation Status

### ✅ **Fully Implemented & Tested**
- ✅ Core annotations (`@Node`, `@Id`, `@Property`, `@GeneratedValue`)
- ✅ `@EnableFalkorDBRepositories` for repository auto-configuration
- ✅ `FalkorDBClient` integration with JFalkorDB driver
- ✅ `FalkorDBTemplate` for custom Cypher queries
- ✅ Basic entity mapping (Java objects ↔ FalkorDB nodes)
- ✅ Entity persistence (save/retrieve operations)
- ✅ **Derived query methods** - Full support for method name-based queries
  - ✅ All comparison operators (=, <>, >, <, >=, <=)
  - ✅ String operations (Like, StartingWith, EndingWith, Containing)
  - ✅ Null checks (IsNull, IsNotNull)
  - ✅ Boolean checks (True, False)
  - ✅ Collection operations (In, NotIn)
  - ✅ Logical operations (And, Or)
  - ✅ Count, exists, and delete queries
  - ✅ Top/First limiting queries
  - ✅ Sorting support
- ✅ **Custom @Query annotation** with Cypher queries
  - ✅ Named parameters with `@Param`
  - ✅ Indexed parameters ($0, $1, etc.)
  - ✅ Count and exists projections
  - ✅ Write operations support
- ✅ Spring Data repository interfaces
- ✅ Raw Cypher query execution with parameters
- ✅ Integration test suite (Twitter social graph with 4 test scenarios)
- ✅ Complete Twitter entity definitions (TwitterUser, Tweet, Hashtag)
- ✅ Comprehensive relationship mapping definitions
- ✅ Graph relationship creation via raw Cypher
- ✅ Query result mapping and conversion
- ✅ Complex analytics and traversal queries
- ✅ **Spring Boot Starter** with auto-configuration
  - ✅ Property-based configuration
  - ✅ Auto-configured beans (Driver, Client, Template, MappingContext)
  - ✅ Repository auto-enablement
  - ✅ Health indicator integration
  - ✅ Configuration metadata for IDE support

### 🚧 **In Progress**
- 🔄 `@Relationship` annotation automatic relationship persistence
- 🔄 Entity converter with automatic relationship traversal

### ⏸️ **Deferred / not supported yet**
- ⏸️ **Reactive repositories** — deferred until JFalkorDB exposes a genuinely non-blocking transport ([jfalkordb#400](https://github.com/FalkorDB/jfalkordb/issues/400)). Do not wrap blocking driver calls in `Mono`/`Flux`.
- ⏸️ **`PlatformTransactionManager` / multi-statement transactions** — there is no `FalkorDBTransactionManager`. Repository methods may still use Spring's `@Transactional` for interceptor participation, but FalkorDB does not provide multi-query atomic commit/rollback through this project today.
- ⏸️ **Derived query methods returning `Page<T>`** — use `FalkorDBRepository.findAll(Pageable)` (or return `List` from derived finders). Full pageable derived-query execution is not implemented yet.

### 📋 **Planned**
- 🎯 Query by Example functionality
- 🎯 Auditing support (`@CreatedDate`, `@LastModifiedDate`)
- 🎯 Advanced relationship mapping automation
- 🎯 Schema migration and evolution tools
- 🎯 Performance optimization and caching

## 🔧 Advanced Configuration

### Disabling Auto-Configuration

To disable specific auto-configuration:

```properties
# Disable repository auto-configuration
spring.data.falkordb.repositories.enabled=false
```

### Connection Pool Settings

```java
@Bean
public FalkorDBClient falkorDBClient() {
    Driver driver = new DriverImpl("localhost", 6379);
    // Configure connection pool if needed
    return new DefaultFalkorDBClient(driver, "myapp");
}
```

### Custom Converters

```java
@Configuration
public class FalkorDBConfig {

    @Bean
    public FalkorDBCustomConversions customConversions() {
        return new FalkorDBCustomConversions(Arrays.asList(
            new LocalDateTimeToStringConverter(),
            new StringToLocalDateTimeConverter()
        ));
    }
}
```

### Transactions (current limitations)

Spring Data FalkorDB does **not** ship a `PlatformTransactionManager` (there is no `FalkorDBTransactionManager` class). You can annotate service/repository methods with `@Transactional` where Spring's infrastructure is present, but that does **not** give multi-statement atomic graph transactions against FalkorDB.

Prefer single Cypher statements (or explicit compensating logic) for consistency until a real transaction manager is implemented.

## 🐛 Troubleshooting

### FalkorDB Connection Issues

**Problem**: `Connection refused` error

**Solution**: Ensure FalkorDB is running:
```bash
# Check if FalkorDB is running
redis-cli -p 6379 ping

# Start FalkorDB with Docker
docker run -p 6379:6379 falkordb/falkordb:latest
```

### Compilation Errors

**Problem**: Java version mismatch

**Solution**: Ensure Java 17+ is installed:
```bash
java --version
export JAVA_HOME=/path/to/java17
```

### Performance Optimization

- Use connection pooling for high-load applications
- Implement caching for frequently accessed data
- Optimize Cypher queries with proper indexing
- Use batch operations for bulk data operations

## 🤝 Contributing

We welcome contributions! Here's how you can help:

1. **🐛 Bug Reports**: Open issues with detailed reproduction steps
2. **💡 Feature Requests**: Suggest new functionality
3. **🔧 Code Contributions**: Submit pull requests with:
   - Clear descriptions
   - Unit tests
   - Documentation updates
4. **📚 Documentation**: Improve docs and examples

### Development Setup

The repository contains two independently versioned Maven projects that share the same release tag:

- root `pom.xml` → `com.falkordb:spring-data-falkordb` (core library)
- `spring-boot-starter-data-falkordb/pom.xml` → `com.falkordb:spring-boot-starter-data-falkordb`

```bash
git clone https://github.com/falkordb/spring-data-falkordb.git
cd spring-data-falkordb

# Core library
./mvnw clean install -DskipTests
./mvnw test

# Spring Boot starter (depends on the core artifact installed above)
./mvnw -f spring-boot-starter-data-falkordb/pom.xml clean test

# Optional Boot installation smoke sample
./mvnw -f examples/spring-boot/pom.xml clean verify
```

### CI/CD

This project uses GitHub Actions for continuous integration and deployment:

- **Build & Test**: Automatically runs on all PRs and pushes to main/release branches
  - Validates code with checkstyle
  - Runs full test suite with FalkorDB integration tests
  - Publishes test reports

- **Publish**: Automatically publishes SNAPSHOT artifacts to Maven repository on merges to main

See [ci/README.md](ci/README.md) for detailed CI/CD documentation.

### Areas Needing Help

- [ ] Query method parsing and generation
- [ ] Spring Boot auto-configuration hardening and tests
- [ ] Reactive programming support (blocked on non-blocking JFalkorDB I/O)
- [ ] `PlatformTransactionManager` for FalkorDB
- [ ] Performance benchmarking
- [ ] Documentation and examples

## 📊 Performance

FalkorDB is the world's fastest graph database, and Spring Data FalkorDB is designed to leverage this performance:

- **Sub-millisecond** query response times
- **High throughput** for concurrent operations
- **Memory efficient** object mapping
- **Optimized** RESP protocol communication

## 🔗 Related Projects

- **[FalkorDB](https://github.com/falkordb/falkordb)**: The fastest graph database
- **[JFalkorDB](https://github.com/falkordb/jfalkordb)**: Official Java client
- **[Spring Data](https://spring.io/projects/spring-data)**: Spring's data access framework
- **[Spring Data Commons](https://github.com/spring-projects/spring-data-commons)**: Foundation for Spring Data projects

## 📜 License

Licensed under the [Apache License, Version 2.0](LICENSE.txt).

## 📞 Support

- **📖 Documentation**: [FalkorDB Docs](https://www.falkordb.com/docs/)
- **💬 Community**: [FalkorDB Discord](https://discord.gg/falkordb)
- **🐛 Issues**: [GitHub Issues](https://github.com/falkordb/spring-data-falkordb/issues)
- **✉️ Email**: [support@falkordb.com](mailto:support@falkordb.com)

---

<div align="center">

**Built with ❤️ by the [FalkorDB](https://falkordb.com) team**

⭐ **Star this repo if you find it useful!** ⭐

</div>
