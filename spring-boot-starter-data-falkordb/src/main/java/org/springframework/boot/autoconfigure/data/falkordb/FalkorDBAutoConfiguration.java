package org.springframework.boot.autoconfigure.data.falkordb;

import com.falkordb.Driver;
import com.falkordb.impl.api.DriverImpl;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.falkordb.core.DefaultFalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBEntityConverter;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBMappingContext;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
import org.springframework.data.falkordb.core.query.FalkorDBQueryRewriter;
import org.springframework.data.mapping.model.EntityInstantiators;

/**
 * Auto-configuration for Spring Data FalkorDB.
 *
 * @author Shahar Biron
 * @since 1.0
 */
@AutoConfiguration
@ConditionalOnClass({Driver.class, FalkorDBTemplate.class})
@EnableConfigurationProperties(FalkorDBProperties.class)
public class FalkorDBAutoConfiguration {

	/**
	 * Creates a FalkorDB driver bean.
	 * @param properties the FalkorDB properties
	 * @return configured FalkorDB driver
	 */
	@Bean
	@ConditionalOnMissingBean
	public Driver falkorDBDriver(FalkorDBProperties properties) {
		FalkorDBConnectionSettings settings = FalkorDBConnectionSettings.from(properties);
		if (settings.authenticated()) {
			return new DriverImpl(settings.host(), settings.port(), settings.username(), settings.password());
		}
		return new DriverImpl(settings.host(), settings.port());
	}

	/**
	 * Creates a FalkorDB client bean.
	 * Requires {@code spring.data.falkordb.database} to be configured (enforced without
	 * Bean Validation so starter-only classpaths fail fast consistently).
	 * @param driver the FalkorDB driver
	 * @param properties the FalkorDB properties
	 * @return configured FalkorDB client
	 */
	@Bean
	@ConditionalOnMissingBean
	public FalkorDBClient falkorDBClient(Driver driver, FalkorDBProperties properties) {
		String database = properties.getDatabase();
		if (database == null || database.isBlank()) {
			throw new BeanCreationException(
					"Failed to create FalkorDBClient: spring.data.falkordb.database must be configured");
		}
		return new DefaultFalkorDBClient(driver, database);
	}

	/**
	 * Creates a FalkorDB mapping context bean.
	 * @return FalkorDB mapping context
	 */
	@Bean
	@ConditionalOnMissingBean
	public FalkorDBMappingContext falkorDBMappingContext() {
		return new DefaultFalkorDBMappingContext();
	}

	/**
	 * Creates a FalkorDB template bean.
	 * Only created if FalkorDBClient is available.
	 * @param client the FalkorDB client
	 * @param mappingContext the mapping context
	 * @return FalkorDB template
	 */
	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnBean(FalkorDBClient.class)
	public FalkorDBTemplate falkorDBTemplate(FalkorDBClient client,
			FalkorDBMappingContext mappingContext,
			ObjectProvider<FalkorDBQueryRewriter> queryRewriterProvider) {
		DefaultFalkorDBEntityConverter converter = new DefaultFalkorDBEntityConverter(
				mappingContext, new EntityInstantiators(), client);
		return new FalkorDBTemplate(client, mappingContext, converter, queryRewriterProvider.getIfAvailable());
	}
}
