# Spring Boot installation smoke sample

This sample verifies that the documented starter dependency resolves from Maven
Central and can start, connect to FalkorDB, save a node, and execute a custom
`@Query`.

Run it with Java 17 and a FalkorDB server listening on `localhost:6379`:

```bash
./mvnw -f examples/spring-boot/pom.xml verify
```

The release workflow runs the sample after publishing the artifacts, with a
fresh local Maven repository and a mirror that allows access only to Maven
Central.
