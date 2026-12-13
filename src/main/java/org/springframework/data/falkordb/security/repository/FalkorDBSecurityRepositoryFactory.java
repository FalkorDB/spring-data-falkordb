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

package org.springframework.data.falkordb.security.repository;

import java.util.Optional;

import org.apiguardian.api.API;

import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.repository.support.FalkorDBEntityInformation;
import org.springframework.data.falkordb.repository.support.FalkorDBRepositoryFactory;
import org.springframework.data.falkordb.security.audit.AuditLogger;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.query.QueryLookupStrategy;
import org.springframework.data.repository.query.ValueExpressionDelegate;
import org.springframework.lang.Nullable;

/**
 * Security-aware extension of {@link FalkorDBRepositoryFactory} that
 * creates {@link SecureFalkorDBRepository} instances as the base class.
 */
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public class FalkorDBSecurityRepositoryFactory extends FalkorDBRepositoryFactory {

	private final FalkorDBTemplate falkorDBTemplate;

	private final @Nullable AuditLogger auditLogger;

	public FalkorDBSecurityRepositoryFactory(FalkorDBTemplate falkorDBTemplate, @Nullable AuditLogger auditLogger) {
		super(falkorDBTemplate);
		this.falkorDBTemplate = falkorDBTemplate;
		this.auditLogger = auditLogger;
	}

	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	protected Object getTargetRepository(RepositoryInformation information) {
		FalkorDBEntityInformation<?, Object> entityInformation = getEntityInformation(information.getDomainType());
		return new SecureFalkorDBRepository(this.falkorDBTemplate, entityInformation, this.auditLogger);
	}

	@Override
	protected Class<?> getRepositoryBaseClass(RepositoryMetadata metadata) {
		return SecureFalkorDBRepository.class;
	}

	@Override
	protected Optional<QueryLookupStrategy> getQueryLookupStrategy(@Nullable QueryLookupStrategy.Key key,
			ValueExpressionDelegate valueExpressionDelegate) {
		// Reuse the same query lookup strategy as the base factory
		return super.getQueryLookupStrategy(key, valueExpressionDelegate);
	}

}
