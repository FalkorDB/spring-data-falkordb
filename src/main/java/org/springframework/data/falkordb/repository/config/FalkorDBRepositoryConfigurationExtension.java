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
package org.springframework.data.falkordb.repository.config;

import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Collections;

import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
import org.springframework.data.falkordb.repository.FalkorDBRepository;
import org.springframework.data.falkordb.repository.support.FalkorDBRepositoryFactoryBean;
import org.springframework.data.repository.config.RepositoryConfigurationExtensionSupport;
import org.springframework.data.repository.config.RepositoryConfigurationSource;
import org.springframework.data.repository.core.RepositoryMetadata;

/**
 * {@link org.springframework.data.repository.config.RepositoryConfigurationExtension} for
 * FalkorDB.
 *
 * @author Shahar Biron
 * @since 1.0
 */
public class FalkorDBRepositoryConfigurationExtension extends RepositoryConfigurationExtensionSupport {

	private static final String FALKORDB_TEMPLATE_REF = "falkorDBTemplateRef";

	@Override
	public String getModuleName() {
		return "FalkorDB";
	}

	@Override
	public String getRepositoryFactoryBeanClassName() {
		return FalkorDBRepositoryFactoryBean.class.getName();
	}

	@Override
	protected String getModulePrefix() {
		return "falkordb";
	}

	@Override
	protected Collection<Class<? extends Annotation>> getIdentifyingAnnotations() {
		return Collections.singleton(org.springframework.data.falkordb.core.schema.Node.class);
	}

	@Override
	protected Collection<Class<?>> getIdentifyingTypes() {
		return Collections.singleton(FalkorDBRepository.class);
	}

	@Override
	public void postProcess(BeanDefinitionBuilder builder, RepositoryConfigurationSource source) {

		source.getAttribute(FALKORDB_TEMPLATE_REF).ifPresent(s -> builder.addPropertyReference("falkorDBTemplate", s));
	}

	@Override
	protected boolean useRepositoryConfiguration(RepositoryMetadata metadata) {
		return metadata.isReactiveRepository() == false;
	}

	@Override
	public String getDefaultNamedQueryLocation() {
		return "META-INF/falkordb-named-queries.properties";
	}

}
