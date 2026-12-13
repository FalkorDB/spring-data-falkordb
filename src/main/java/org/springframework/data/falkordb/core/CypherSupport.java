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
package org.springframework.data.falkordb.core;

import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.util.Assert;

/**
 * Helpers for safely rendering user supplied fragments into Cypher statements.
 *
 * @author FalkorDB (adapted from Spring Data Neo4j sort expression handling)
 * @since 1.0
 */
public final class CypherSupport {

	private static final Pattern SIMPLE_IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

	private CypherSupport() {
	}

	/**
	 * Escapes a single identifier (label, property or relationship type) by quoting it
	 * with backticks. Embedded backticks are doubled, so the result can never break out
	 * of the identifier.
	 * @param identifier the identifier to escape
	 * @return the quoted identifier
	 */
	public static String escapeIdentifier(String identifier) {
		Assert.hasText(identifier, "Identifier must not be null or empty");
		return "`" + identifier.replace("`", "``") + "`";
	}

	/**
	 * Renders the given {@link Sort} as the expression list of an {@code ORDER BY}
	 * clause (without the keyword). Each sort property is treated as a (possibly dotted)
	 * property path on {@code alias} and every segment is escaped, so sort input coming
	 * from untrusted sources (e.g. HTTP request parameters) cannot inject Cypher.
	 * @param alias the variable the properties belong to, must be a simple identifier
	 * @param sort the sort to render
	 * @return the rendered sort items, empty if {@code sort} is unsorted
	 */
	public static String renderSortItems(String alias, Sort sort) {
		Assert.isTrue(alias != null && SIMPLE_IDENTIFIER.matcher(alias).matches(),
				() -> "Alias must be a simple identifier but was: " + alias);
		Assert.notNull(sort, "Sort must not be null");
		return sort.stream()
			.map(order -> alias + "." + renderPropertyPath(order.getProperty()) + " " + order.getDirection().name())
			.collect(Collectors.joining(", "));
	}

	private static String renderPropertyPath(String property) {
		return Arrays.stream(property.split("\\.", -1))
			.map(CypherSupport::escapeIdentifier)
			.collect(Collectors.joining("."));
	}

}
