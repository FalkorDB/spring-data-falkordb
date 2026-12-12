/*
 * Copyright (c) 2023-2025 FalkorDB Ltd.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.springframework.data.falkordb.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.falkordb.core.DefaultFalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBEntityConverter;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBMappingContext;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.core.schema.Property;
import org.springframework.data.falkordb.core.schema.Relationship;
import org.springframework.data.mapping.model.EntityInstantiators;

import com.falkordb.impl.api.DriverImpl;

/**
 * Integration tests for {@link FalkorDBTemplate} behaviour ported from upstream Spring
 * Data Neo4j fixes.
 *
 * @author FalkorDB
 */
class FalkorDBTemplateIntegrationTest {

	private FalkorDBTemplate template;

	@BeforeEach
	void setUp() {
		FalkorDBClient client = new DefaultFalkorDBClient(new DriverImpl("localhost", 6379), "test_template_it");
		DefaultFalkorDBMappingContext mappingContext = new DefaultFalkorDBMappingContext();
		this.template = new FalkorDBTemplate(client, mappingContext,
				new DefaultFalkorDBEntityConverter(mappingContext, new EntityInstantiators(), client));
		cleanDatabase();
	}

	@AfterEach
	void tearDown() {
		cleanDatabase();
	}

	private void cleanDatabase() {
		this.template.query("MATCH (n) DETACH DELETE n", Collections.emptyMap(), result -> null);
	}

	// Port of spring-projects/spring-data-neo4j#2946
	@Test
	void readingCyclicRelationshipsShouldTerminateAndReuseVisitedNodes() {
		this.template.query("CREATE (a:CycleNode {name: 'a'})-[:NEXT]->(b:CycleNode {name: 'b'}), (b)-[:NEXT]->(a)",
				Collections.emptyMap(), result -> null);

		List<CycleNode> nodes = this.template.query(
				"MATCH (n:CycleNode {name: 'a'}) RETURN n, id(n) AS id", Collections.emptyMap(), CycleNode.class);

		assertThat(nodes).hasSize(1);
		CycleNode a = nodes.get(0);
		assertThat(a.name).isEqualTo("a");
		assertThat(a.next).isNotNull().isNotSameAs(a);
		assertThat(a.next.name).isEqualTo("b");
		assertThat(a.next.next).isSameAs(a);
	}

	// Port of spring-projects/spring-data-neo4j#3136
	@Test
	void queryForObjectShouldRejectMoreThanOneResult() {
		this.template.query("CREATE (:SortNode {name: 'a'}), (:SortNode {name: 'b'}), (:SortNode {name: 'c'})",
				Collections.emptyMap(), result -> null);

		assertThatExceptionOfType(IncorrectResultSizeDataAccessException.class)
			.isThrownBy(() -> this.template.queryForObject("MATCH (n:SortNode) RETURN n", Collections.emptyMap(),
					SortNode.class))
			.satisfies(ex -> {
				assertThat(ex.getExpectedSize()).isEqualTo(1);
				assertThat(ex.getActualSize()).isEqualTo(3);
			});
		assertThat(this.template.queryForObject("MATCH (n:SortNode {name: 'a'}) RETURN n", Collections.emptyMap(),
				SortNode.class))
			.hasValueSatisfying(node -> assertThat(node.name).isEqualTo("a"));
	}

	// Port of spring-projects/spring-data-neo4j#3104
	@Test
	void findAllWithSortShouldOrderAndNotAllowInjection() {
		this.template.query("CREATE (:SortNode {name: 'b'}), (:SortNode {name: 'a'})", Collections.emptyMap(),
				result -> null);

		assertThat(this.template.findAll(SortNode.class, Sort.by(Sort.Direction.DESC, "name")))
			.extracting(node -> node.name)
			.containsExactly("b", "a");
		assertThat(this.template.findAll(SortNode.class, Sort.by("name LIMIT 0"))).hasSize(2);
	}

	@Node("CycleNode")
	static class CycleNode {

		@Property("name")
		String name;

		@Relationship(value = "NEXT", direction = Relationship.Direction.OUTGOING)
		CycleNode next;

	}

	@Node("SortNode")
	static class SortNode {

		@Property("name")
		String name;

	}

}
