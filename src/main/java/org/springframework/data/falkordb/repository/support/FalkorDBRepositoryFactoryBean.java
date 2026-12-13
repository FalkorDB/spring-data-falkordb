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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;
import org.springframework.util.Assert;

/**
 * {@link org.springframework.beans.factory.FactoryBean} to create
 * {@link org.springframework.data.falkordb.repository.FalkorDBRepository} instances.
 *
 * @param <T> repository type
 * @param <S> entity type
 * @param <ID> entity identifier type
 * @author Shahar Biron
 * @since 1.0
 */
public class FalkorDBRepositoryFactoryBean<T extends Repository<S, ID>, S, ID>
		extends RepositoryFactoryBeanSupport<T, S, ID> {

	private FalkorDBTemplate falkorDBTemplate;

	/**
	 * Creates a new {@link FalkorDBRepositoryFactoryBean} for the given repository
	 * interface.
	 * @param repositoryInterface must not be {@literal null}.
	 */
	public FalkorDBRepositoryFactoryBean(Class<? extends T> repositoryInterface) {
		super(repositoryInterface);
	}

	/**
	 * Configures the {@link FalkorDBTemplate} to be used.
	 * @param falkorDBTemplate the FalkorDB template
	 */
	@Autowired
	public void setFalkorDBTemplate(FalkorDBTemplate falkorDBTemplate) {
		this.falkorDBTemplate = falkorDBTemplate;
		setMappingContext(falkorDBTemplate.getMappingContext());
	}

	@Override
	public void setMappingContext(MappingContext<?, ?> mappingContext) {
		super.setMappingContext(mappingContext);
	}

	@Override
	protected RepositoryFactorySupport createRepositoryFactory() {
		Assert.state(falkorDBTemplate != null, "FalkorDBTemplate must not be null");
		return new FalkorDBRepositoryFactory(falkorDBTemplate);
	}

	@Override
	public void afterPropertiesSet() {
		Assert.state(falkorDBTemplate != null, "FalkorDBTemplate must not be null");
		super.afterPropertiesSet();
	}

}
