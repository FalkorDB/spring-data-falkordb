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
package org.springframework.data.falkordb.core.mapping;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.core.schema.Property;
import org.springframework.data.falkordb.core.schema.Relationship;
import org.springframework.data.mapping.model.EntityInstantiators;

/**
 * Tests for reusing already visited nodes while reading related entities.
 *
 * @author FalkorDB
 */
class DefaultFalkorDBEntityConverterVisitedNodesTests {

	private final DefaultFalkorDBEntityConverter converter = new DefaultFalkorDBEntityConverter(
			new DefaultFalkorDBMappingContext(), new EntityInstantiators());

	@Test
	void distinctNodesSharingAnIdPropertyShouldNotBeConflated() {
		com.falkordb.graph_entities.Node parent = node(10, "parent");
		com.falkordb.graph_entities.Node first = node(11, "first");
		first.addProperty("id", "shared");
		com.falkordb.graph_entities.Node second = node(12, "second");
		second.addProperty("id", "shared");

		TreeNode result = this.converter.read(TreeNode.class, record(parent, List.of(first, second)));

		assertThat(result.children).extracting(child -> child.name).containsExactly("first", "second");
	}

	@Test
	void rootReadWithoutIdAliasShouldBeReusedWhenReferencedAgain() {
		com.falkordb.graph_entities.Node root = node(10, "root");

		TreeNode result = this.converter.read(TreeNode.class, record(root, List.of(root)));

		assertThat(result.children).singleElement().isSameAs(result);
	}

	@Test
	void flattenedProjectionShouldUseExplicitNodeIdAlias() {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("nodeId", 10L);
		data.put("name", "root");
		data.put("children", List.of(node(10, "root")));

		TreeNode result = this.converter.read(TreeNode.class, record(data));

		assertThat(result.children).singleElement().isSameAs(result);
	}

	@Test
	void nodeThatFailedToConvertShouldNotBeReusedLater() {
		com.falkordb.graph_entities.Node parent = node(10, "parent");
		com.falkordb.graph_entities.Node broken = node(11, "broken");
		broken.addProperty("age", "not a number");

		TreeNode result = this.converter.read(TreeNode.class, record(parent, List.of(broken, broken)));

		assertThat(result.children).isEmpty();
	}

	private static com.falkordb.graph_entities.Node node(long internalId, String name) {
		com.falkordb.graph_entities.Node node = new com.falkordb.graph_entities.Node();
		node.setId(internalId);
		node.addProperty("name", name);
		return node;
	}

	private static FalkorDBClient.Record record(Object node, List<Object> children) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("n", node);
		data.put("children", children);
		return record(data);
	}

	private static FalkorDBClient.Record record(Map<String, Object> data) {
		return new FalkorDBClient.Record() {

			@Override
			public Object get(int index) {
				return null;
			}

			@Override
			public Object get(String key) {
				return data.get(key);
			}

			@Override
			public Iterable<String> keys() {
				return data.keySet();
			}

			@Override
			public int size() {
				return data.size();
			}

			@Override
			public Iterable<Object> values() {
				return data.values();
			}

		};
	}

	@Node("TreeNode")
	static class TreeNode {

		@Property("name")
		String name;

		@Property("age")
		Integer age;

		@Relationship(value = "CHILD", direction = Relationship.Direction.OUTGOING)
		List<TreeNode> children;

	}

}
