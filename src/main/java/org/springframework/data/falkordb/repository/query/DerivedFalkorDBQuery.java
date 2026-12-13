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

package org.springframework.data.falkordb.repository.query;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.falkordb.core.FalkorDBOperations;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBPersistentEntity;
import org.springframework.data.repository.query.RepositoryQuery;
import org.springframework.data.repository.query.ResultProcessor;
import org.springframework.data.repository.query.parser.PartTree;

/**
 * {@link RepositoryQuery} implementation that executes derived queries based on method
 * names.
 *
 * @author Shahar Biron (FalkorDB adaptation)
 * @since 1.0
 */
public class DerivedFalkorDBQuery implements RepositoryQuery {

	/**
	 * The query method.
	 */
	private final FalkorDBQueryMethod queryMethod;

	/**
	 * The FalkorDB operations.
	 */
	private final FalkorDBOperations operations;

	/**
	 * The query generator.
	 */
	private final DerivedCypherQueryGenerator queryGenerator;

	/**
	 * The part tree for the query.
	 */
	private final PartTree partTree;

	/**
	 * Creates a new {@link DerivedFalkorDBQuery}.
	 * @param method must not be {@literal null}.
	 * @param falkorDBOperations must not be {@literal null}. 
	 */
	public DerivedFalkorDBQuery(final FalkorDBQueryMethod method, final FalkorDBOperations falkorDBOperations) {
		this.queryMethod = method;
		this.operations = falkorDBOperations;
		this.partTree = new PartTree(method.getName(), method.getEntityInformation().getJavaType());

		DefaultFalkorDBPersistentEntity<?> entity = (DefaultFalkorDBPersistentEntity<?>) method.getMappingContext()
			.getRequiredPersistentEntity(method.getEntityInformation().getJavaType());

		this.queryGenerator = new DerivedCypherQueryGenerator(partTree, entity, method.getMappingContext());
	}

	@Override
	public Object execute(final Object[] parameters) {

		// Extract Sort parameter if present
		Sort sort = Sort.unsorted();
		Object[] queryParameters = parameters;

		if (parameters != null && parameters.length > 0) {
			Object lastParam = parameters[parameters.length - 1];
			if (lastParam instanceof Sort) {
				sort = (Sort) lastParam;
				// Remove Sort from parameters array
				queryParameters = new Object[parameters.length - 1];
				System.arraycopy(parameters, 0, queryParameters, 0, parameters.length - 1);
			}
		}

		// Generate the Cypher query
		CypherQuery cypherQuery = queryGenerator.createQuery(sort, queryParameters);

		ResultProcessor processor = queryMethod.getResultProcessor();
		Class<?> typeToRead = queryMethod.getTypeToRead();
		Class<?> domainType = queryMethod.getRepositoryDomainType();

		// Handle delete queries
		if (partTree.isDelete()) {
			operations.query(cypherQuery.getQuery(), cypherQuery.getParameters(), Object.class);
			return null;
		}

		// Handle count queries
		if (partTree.isCountProjection()) {
			List<Long> results = operations.query(cypherQuery.getQuery(), cypherQuery.getParameters(), Long.class);
			Long count = results.isEmpty() ? 0L : results.get(0);
			return processor.processResult(count);
		}

		// Handle exists queries
		if (partTree.isExistsProjection()) {
			List<Boolean> results = operations.query(cypherQuery.getQuery(), cypherQuery.getParameters(),
					Boolean.class);
			Boolean exists = results.isEmpty() ? false : results.get(0);
			return processor.processResult(exists);
		}

		// Handle collection queries
		if (queryMethod.isCollectionQuery()) {
			return processor.processResult(
					operations.query(cypherQuery.getQuery(), cypherQuery.getParameters(), typeToRead, domainType));
		}

		// Single result query
		Optional<?> result = operations.queryForObject(cypherQuery.getQuery(), cypherQuery.getParameters(),
				typeToRead, domainType);
		return processor.processResult(result.orElse(null));
	}

	@Override
	public FalkorDBQueryMethod getQueryMethod() {
		return queryMethod;
	}

}
