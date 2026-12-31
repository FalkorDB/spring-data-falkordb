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

package org.springframework.boot.autoconfigure.data.falkordb;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;

import com.falkordb.Driver;
import com.falkordb.impl.api.DriverImpl;

/**
 * Tests for {@link FalkorDBAutoConfiguration} and {@link FalkorDBConnectionSettings}.
 *
 * @author Shahar Biron
 */
class FalkorDBAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(FalkorDBAutoConfiguration.class));

	@Test
	void createsCoreBeansWhenDatabaseConfigured() {
		this.contextRunner
				.withPropertyValues("spring.data.falkordb.database=autoconfig-test",
						"spring.data.falkordb.uri=falkordb://127.0.0.1:6379")
				.run(context -> {
					assertThat(context).hasSingleBean(Driver.class);
					assertThat(context).hasSingleBean(FalkorDBClient.class);
					assertThat(context).hasSingleBean(FalkorDBMappingContext.class);
					assertThat(context).hasSingleBean(FalkorDBTemplate.class);
					assertThat(context).hasSingleBean(FalkorDBProperties.class);
					assertThat(context.getBean(FalkorDBProperties.class).getDatabase()).isEqualTo("autoconfig-test");
				});
	}

	@Test
	void failsFastWhenDatabaseMissingWithoutRelyingOnBeanValidation() {
		// Enforced in FalkorDBAutoConfiguration.falkorDBClient so starter-only
		// classpaths (no spring-boot-starter-validation) still fail fast.
		this.contextRunner.withPropertyValues("spring.data.falkordb.uri=falkordb://127.0.0.1:6379")
				.run(context -> {
					assertThat(context).hasFailed();
					assertThat(context.getStartupFailure()).hasMessageContaining("spring.data.falkordb.database");
				});
	}

	@Test
	void honorsUserProvidedDriverBean() {
		this.contextRunner.withUserConfiguration(CustomDriverConfig.class)
				.withPropertyValues("spring.data.falkordb.database=autoconfig-test").run(context -> {
					assertThat(context).hasSingleBean(Driver.class);
					assertThat(context.getBean(Driver.class)).isSameAs(CustomDriverConfig.DRIVER);
					assertThat(context).hasSingleBean(FalkorDBClient.class);
					assertThat(context).hasSingleBean(FalkorDBTemplate.class);
				});
	}

	@Test
	void acceptsDedicatedUsernamePasswordProperties() {
		this.contextRunner.withPropertyValues("spring.data.falkordb.database=autoconfig-test",
				"spring.data.falkordb.uri=falkordb://127.0.0.1:6379", "spring.data.falkordb.username=alice",
				"spring.data.falkordb.password=secret").run(context -> {
					assertThat(context).hasSingleBean(Driver.class);
					assertThat(context.getBean(FalkorDBProperties.class).getUsername()).isEqualTo("alice");
					assertThat(context.getBean(FalkorDBProperties.class).getPassword()).isEqualTo("secret");
				});
	}

	@Test
	void usernamePropertyOverrideKeepsUriPassword() {
		FalkorDBProperties properties = new FalkorDBProperties();
		properties.setUri("falkordb://alice:secret@localhost:6379");
		properties.setUsername("bob");

		FalkorDBConnectionSettings settings = FalkorDBConnectionSettings.from(properties);

		assertThat(settings.authenticated()).isTrue();
		assertThat(settings.username()).isEqualTo("bob");
		assertThat(settings.password()).isEqualTo("secret");
	}

	@Test
	void passwordOnlyUsesDefaultAclUser() {
		FalkorDBProperties properties = new FalkorDBProperties();
		properties.setUri("falkordb://localhost:6379");
		properties.setPassword("requirepass-secret");

		FalkorDBConnectionSettings settings = FalkorDBConnectionSettings.from(properties);

		assertThat(settings.authenticated()).isTrue();
		assertThat(settings.username()).isEqualTo(FalkorDBConnectionSettings.DEFAULT_ACL_USERNAME);
		assertThat(settings.password()).isEqualTo("requirepass-secret");
	}

	@Test
	void passwordPropertyOverrideKeepsUriUsername() {
		FalkorDBProperties properties = new FalkorDBProperties();
		properties.setUri("falkordb://alice:from-uri@localhost:6379");
		properties.setPassword("from-property");

		FalkorDBConnectionSettings settings = FalkorDBConnectionSettings.from(properties);

		assertThat(settings.username()).isEqualTo("alice");
		assertThat(settings.password()).isEqualTo("from-property");
	}

	@Configuration(proxyBeanMethods = false)
	static class CustomDriverConfig {

		static final Driver DRIVER = new DriverImpl("127.0.0.1", 6379);

		@Bean
		Driver falkorDBDriver() {
			return DRIVER;
		}

	}

}
