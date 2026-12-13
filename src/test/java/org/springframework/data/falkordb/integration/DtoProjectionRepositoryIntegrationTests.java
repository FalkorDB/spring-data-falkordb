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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.falkordb.core.DefaultFalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBEntityConverter;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBMappingContext;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
import org.springframework.data.falkordb.core.query.RewrittenQuery;
import org.springframework.data.falkordb.core.schema.Id;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.repository.FalkorDBRepository;
import org.springframework.data.falkordb.repository.config.EnableFalkorDBRepositories;
import org.springframework.data.falkordb.repository.query.Query;
import org.springframework.data.mapping.model.EntityInstantiators;
import org.springframework.data.repository.query.Param;

import com.falkordb.Driver;
import com.falkordb.impl.api.DriverImpl;

@Timeout(30)
class DtoProjectionRepositoryIntegrationTests {

	private AnnotationConfigApplicationContext context;
	private FalkorDBTemplate template;
	private SkillProjectionRepository repository;
	private QueryDomains queryDomains;

	@BeforeEach
	@Timeout(30)
	void setUp() {
		context = new AnnotationConfigApplicationContext(TestConfig.class);
		template = context.getBean(FalkorDBTemplate.class);
		repository = context.getBean(SkillProjectionRepository.class);
		queryDomains = context.getBean(QueryDomains.class);

		// Clean slate
		template.query("MATCH (n) DETACH DELETE n", Collections.emptyMap(), r -> null);

		// Seed data
		template.query("CREATE (:Skill {name: 'Java'})-[:IS_PART_OF]->(:Field {name: 'Backend'})",
				Collections.emptyMap(), r -> null);
		template.query("MATCH (s:Skill {name: 'Java'}) CREATE (s)-[:IS_PART_OF]->(:Field {name: 'JVM'})",
				Collections.emptyMap(), r -> null);
	}

	@AfterEach
	@Timeout(30)
	void tearDown() {
		try {
			if (template != null) {
				template.query("MATCH (n) DETACH DELETE n", Collections.emptyMap(), r -> null);
			}
		}
		finally {
			if (context != null) {
				context.close();
			}
		}
	}

	@Test
	void shouldMapClassBasedDtoProjectionFromCustomQuery() {
		List<SkillField> results = repository.findSkillsWithFields();

		assertThat(results).hasSize(1);
		SkillField dto = results.get(0);
		assertThat(dto.skill().getName()).isEqualTo("Java");
		assertThat(dto.fields()).extracting(Field::getName).containsExactlyInAnyOrder("Backend", "JVM");
		assertThat(queryDomains.types).containsExactly(Skill.class);
	}

	@Test
	void shouldMapSingleClassBasedDtoProjectionFromCustomQuery() {
		SkillField dto = repository.findSkillWithFields("Java");

		assertThat(dto.skill().getName()).isEqualTo("Java");
		assertThat(dto.fields()).extracting(Field::getName).containsExactlyInAnyOrder("Backend", "JVM");
		assertThat(repository.findSkillWithFields("missing")).isNull();
		assertThat(queryDomains.types).containsExactly(Skill.class, Skill.class);
	}

	@Test
	void shouldRewriteDerivedProjectionUsingTheRepositoryDomainType() {
		assertThat(repository.findByName("Java")).containsExactly(new SkillName("Java"));
		assertThat(queryDomains.types).containsExactly(Skill.class);
	}

	interface SkillProjectionRepository extends FalkorDBRepository<Skill, String> {

		@Query("""
			MATCH (s:Skill)
			OPTIONAL MATCH (s)-[:IS_PART_OF]->(f:Field)
			RETURN s AS skill, collect(f) AS fields
		""")
		List<SkillField> findSkillsWithFields();

		@Query("""
			MATCH (s:Skill {name: $name})
			OPTIONAL MATCH (s)-[:IS_PART_OF]->(f:Field)
			RETURN s AS skill, collect(f) AS fields
		""")
		SkillField findSkillWithFields(@Param("name") String name);

		List<SkillName> findByName(String name);
	}

	@Node("Skill")
	static class Skill {
		// These fixture names are assigned natural keys, not generated graph IDs.
		@Id
		private String name;

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}
	}

	@Node("Field")
	static class Field {
		@Id
		private String name;

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}
	}

	record SkillField(Skill skill, List<Field> fields) {
	}

	record SkillName(String name) {
	}

	static class QueryDomains {
		private final List<Class<?>> types = new ArrayList<>();
	}

	@Configuration
	@EnableFalkorDBRepositories(basePackageClasses = SkillProjectionRepository.class, considerNestedRepositories = true)
	static class TestConfig {

		@Bean
		public Driver falkorDBDriver() {
			return new DriverImpl(System.getProperty("falkordb.test.host", "localhost"),
					Integer.getInteger("falkordb.test.port", 6379));
		}

		@Bean
		public FalkorDBClient falkorDBClient(Driver driver) {
			return new DefaultFalkorDBClient(driver, "test_dto_projection");
		}

		@Bean
		public FalkorDBMappingContext falkorDBMappingContext() {
			return new DefaultFalkorDBMappingContext();
		}

		@Bean
		public QueryDomains queryDomains() {
			return new QueryDomains();
		}

		@Bean
		public FalkorDBTemplate falkorDBTemplate(FalkorDBClient client, FalkorDBMappingContext mappingContext,
				QueryDomains queryDomains) {
			EntityInstantiators instantiators = new EntityInstantiators();
			DefaultFalkorDBEntityConverter converter = new DefaultFalkorDBEntityConverter(mappingContext,
					instantiators, client);
			return new FalkorDBTemplate(client, mappingContext, converter, (cypher, parameters, domainType) -> {
				if (domainType != null) {
					queryDomains.types.add(domainType);
				}
				return RewrittenQuery.of(cypher, parameters);
			});
		}
	}
}
