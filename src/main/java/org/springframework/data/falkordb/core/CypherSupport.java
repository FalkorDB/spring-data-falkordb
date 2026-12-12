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
