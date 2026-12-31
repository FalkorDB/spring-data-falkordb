/*
 * Copyright 2011-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.data.falkordb.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.falkordb.core.DefaultFalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBEntityConverter;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBMappingContext;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
import org.springframework.data.falkordb.core.schema.Id;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.core.schema.Property;
import org.springframework.data.falkordb.repository.FalkorDBRepository;
import org.springframework.data.falkordb.repository.config.EnableFalkorDBRepositories;
import org.springframework.data.falkordb.repository.query.Query;
import org.springframework.data.mapping.model.EntityInstantiators;
import org.springframework.data.repository.query.Param;

import com.falkordb.Driver;
import com.falkordb.impl.api.DriverImpl;

/**
 * Verifies derived queries, custom {@code @Query} mapping, and {@link Page} support
 * against a live FalkorDB instance.
 *
 * @author Shahar Biron
 */
@Timeout(30)
class DerivedQueryAndPaginationIntegrationTests {

	private AnnotationConfigApplicationContext context;

	private FalkorDBTemplate template;

	private PersonQueryRepository repository;

	@BeforeEach
	@Timeout(30)
	void setUp() {
		this.context = new AnnotationConfigApplicationContext(TestConfig.class);
		this.template = this.context.getBean(FalkorDBTemplate.class);
		this.repository = this.context.getBean(PersonQueryRepository.class);
		this.template.query("MATCH (n) DETACH DELETE n", Collections.emptyMap(), r -> null);

		Person alice = new Person("Alice", 30);
		Person bob = new Person("Bob", 25);
		Person carol = new Person("Carol", 40);
		Person dave = new Person("Dave", 35);
		this.repository.save(alice);
		this.repository.save(bob);
		this.repository.save(carol);
		this.repository.save(dave);
	}

	@AfterEach
	@Timeout(30)
	void tearDown() {
		try {
			if (this.template != null) {
				this.template.query("MATCH (n) DETACH DELETE n", Collections.emptyMap(), r -> null);
			}
		}
		finally {
			if (this.context != null) {
				this.context.close();
			}
		}
	}

	@Test
	void derivedFindersWork() {
		Optional<Person> alice = this.repository.findByName("Alice");
		assertThat(alice).isPresent();
		assertThat(alice.get().getAge()).isEqualTo(30);

		List<Person> older = this.repository.findByAgeGreaterThan(30);
		assertThat(older).extracting(Person::getName).containsExactlyInAnyOrder("Carol", "Dave");
		assertThat(this.repository.countByAge(25)).isEqualTo(1);
		assertThat(this.repository.existsByName("Bob")).isTrue();
		assertThat(this.repository.existsByName("Nobody")).isFalse();
	}

	@Test
	void customQueryMapsEntities() {
		List<Person> people = this.repository.findPeopleOlderThan(28);
		assertThat(people).extracting(Person::getName).containsExactlyInAnyOrder("Alice", "Carol", "Dave");
	}

	@Test
	void findAllPageableReturnsSliceAndTotals() {
		// findAll(Pageable) is supported on FalkorDBRepository. Derived finders that
		// return Page<> are not yet fully implemented (they currently resolve as
		// single-result queries).
		Page<Person> page = this.repository.findAll(PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "name")));

		assertThat(page.getTotalElements()).isEqualTo(4);
		assertThat(page.getTotalPages()).isEqualTo(2);
		assertThat(page.getContent()).hasSize(2);
		assertThat(page.getContent()).extracting(Person::getName).containsExactly("Alice", "Bob");

		Page<Person> second = this.repository.findAll(PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "name")));
		assertThat(second.getContent()).extracting(Person::getName).containsExactly("Carol", "Dave");
		assertThat(second.isLast()).isTrue();
	}

	interface PersonQueryRepository extends FalkorDBRepository<Person, Long> {

		Optional<Person> findByName(String name);

		List<Person> findByAgeGreaterThan(int age);

		long countByAge(int age);

		boolean existsByName(String name);

		@Query("""
				MATCH (n:Person)
				WHERE n.age > $minAge
				RETURN n
				""")
		List<Person> findPeopleOlderThan(@Param("minAge") int minAge);

	}

	@Node("Person")
	static class Person {

		@Id
		@org.springframework.data.falkordb.core.schema.GeneratedValue
		private Long id;

		@Property("name")
		private String name;

		private int age;

		Person() {
		}

		Person(String name, int age) {
			this.name = name;
			this.age = age;
		}

		public Long getId() {
			return this.id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getName() {
			return this.name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public int getAge() {
			return this.age;
		}

		public void setAge(int age) {
			this.age = age;
		}

	}

	@Configuration
	@EnableFalkorDBRepositories(basePackageClasses = PersonQueryRepository.class, considerNestedRepositories = true)
	static class TestConfig {

		@Bean
		Driver falkorDBDriver() {
			return new DriverImpl(System.getProperty("falkordb.test.host", "localhost"),
					Integer.getInteger("falkordb.test.port", 6379));
		}

		@Bean
		FalkorDBClient falkorDBClient(Driver driver) {
			return new DefaultFalkorDBClient(driver, "test_derived_query_pagination");
		}

		@Bean
		FalkorDBMappingContext falkorDBMappingContext() {
			return new DefaultFalkorDBMappingContext();
		}

		@Bean
		FalkorDBTemplate falkorDBTemplate(FalkorDBClient client, FalkorDBMappingContext mappingContext) {
			DefaultFalkorDBEntityConverter converter = new DefaultFalkorDBEntityConverter(mappingContext,
					new EntityInstantiators(), client);
			return new FalkorDBTemplate(client, mappingContext, converter);
		}

	}

}
