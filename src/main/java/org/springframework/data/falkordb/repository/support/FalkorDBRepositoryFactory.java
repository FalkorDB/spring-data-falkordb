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
package org.springframework.data.falkordb.repository.support;

import java.util.Optional;

import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
import org.springframework.data.falkordb.core.mapping.FalkorDBPersistentEntity;
import org.springframework.data.falkordb.core.mapping.FalkorDBPersistentProperty;
import org.springframework.data.falkordb.repository.query.DerivedFalkorDBQuery;
import org.springframework.data.falkordb.repository.query.FalkorDBQueryMethod;
import org.springframework.data.falkordb.repository.query.StringBasedFalkorDBQuery;
import org.springframework.data.projection.ProjectionFactory;
import org.springframework.data.repository.core.NamedQueries;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;
import org.springframework.data.repository.query.QueryLookupStrategy;
import org.springframework.data.repository.query.RepositoryQuery;
import org.springframework.data.repository.query.ValueExpressionDelegate;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import java.lang.reflect.Method;

/**
 * Factory to create
 * {@link org.springframework.data.falkordb.repository.FalkorDBRepository} instances.
 *
 * @author Shahar Biron
 * @since 1.0
 */
public class FalkorDBRepositoryFactory extends RepositoryFactorySupport {

	private final FalkorDBTemplate falkorDBTemplate;

	private final FalkorDBMappingContext mappingContext;

	/**
	 * Creates a new {@link FalkorDBRepositoryFactory} with the given
	 * {@link FalkorDBTemplate}.
	 * @param falkorDBTemplate must not be {@literal null}
	 */
	public FalkorDBRepositoryFactory(FalkorDBTemplate falkorDBTemplate) {

		Assert.notNull(falkorDBTemplate, "FalkorDBTemplate must not be null");

		this.falkorDBTemplate = falkorDBTemplate;
		this.mappingContext = falkorDBTemplate.getMappingContext();
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T, ID> FalkorDBEntityInformation<T, ID> getEntityInformation(Class<T> domainClass) {

		FalkorDBPersistentEntity<?> entity = mappingContext.getRequiredPersistentEntity(domainClass);

		return new FalkorDBEntityInformationImpl<>((FalkorDBPersistentEntity<T>) entity);
	}

	@Override
	protected Object getTargetRepository(RepositoryInformation information) {
		FalkorDBEntityInformation<?, Object> entityInformation = getEntityInformation(information.getDomainType());
		return getTargetRepositoryViaReflection(information, falkorDBTemplate, entityInformation);
	}

	@Override
	protected Class<?> getRepositoryBaseClass(RepositoryMetadata metadata) {
		return SimpleFalkorDBRepository.class;
	}

	@Override
	protected Optional<QueryLookupStrategy> getQueryLookupStrategy(@Nullable QueryLookupStrategy.Key key,
			ValueExpressionDelegate valueExpressionDelegate) {
		// Always return a query lookup strategy to support query methods
		return Optional.of(new FalkorDBQueryLookupStrategy(falkorDBTemplate, mappingContext));
	}

	/**
	 * Query lookup strategy for FalkorDB repositories.
	 */
	private class FalkorDBQueryLookupStrategy implements QueryLookupStrategy {

		private final FalkorDBTemplate template;
		private final FalkorDBMappingContext context;

		public FalkorDBQueryLookupStrategy(FalkorDBTemplate template, FalkorDBMappingContext context) {
			this.template = template;
			this.context = context;
		}

		@Override
		public RepositoryQuery resolveQuery(Method method, RepositoryMetadata metadata, ProjectionFactory factory,
				NamedQueries namedQueries) {

			FalkorDBQueryMethod queryMethod = new FalkorDBQueryMethod(method, metadata, factory, context);

			// Check if the method has an annotated query
			if (queryMethod.hasAnnotatedQuery()) {
				return new StringBasedFalkorDBQuery(queryMethod, template);
			}

			// For derived queries, use DerivedFalkorDBQuery
			return new DerivedFalkorDBQuery(queryMethod, template);
		}

	}

	/**
	 * Simple implementation of {@link FalkorDBEntityInformation}.
	 *
	 * @param <T> entity type
	 * @param <ID> identifier type
	 */
	private static class FalkorDBEntityInformationImpl<T, ID> implements FalkorDBEntityInformation<T, ID> {

		private final FalkorDBPersistentEntity<T> entity;

		FalkorDBEntityInformationImpl(FalkorDBPersistentEntity<T> entity) {
			this.entity = entity;
		}

		@Override
		@SuppressWarnings("unchecked")
		public ID getId(T t) {
			if (t == null) {
				return null;
			}
			return (ID) entity.getIdentifierAccessor(t).getIdentifier();
		}

		@Override
		@SuppressWarnings("unchecked")
		public Class<ID> getIdType() {
			return (Class<ID>) entity.getRequiredIdProperty().getType();
		}

		@Override
		public Class<T> getJavaType() {
			return entity.getType();
		}

		@Override
		public String getPrimaryLabel() {
			return entity.getPrimaryLabel();
		}

		@Override
		public String[] getLabels() {
			return entity.getLabels();
		}

		@Override
		public boolean isNew(T t) {
			return getId(t) == null;
		}

	}

}
