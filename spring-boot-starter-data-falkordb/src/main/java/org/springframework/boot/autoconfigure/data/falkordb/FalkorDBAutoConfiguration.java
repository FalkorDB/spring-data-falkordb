package org.springframework.boot.autoconfigure.data.falkordb;

import java.net.URI;

import com.falkordb.Driver;
import com.falkordb.impl.api.DriverImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.falkordb.core.DefaultFalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBClient;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.core.query.FalkorDBQueryRewriter;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBEntityConverter;
import org.springframework.data.falkordb.core.mapping.DefaultFalkorDBMappingContext;
import org.springframework.data.falkordb.core.mapping.FalkorDBMappingContext;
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
		String rawUri = properties.getUri();

		// Supported formats:
		// - falkordb://host:port
		// - falkordb://user:pass@host:port
		// - redis://host:port
		// - redis://user:pass@host:port
		// - host:port (scheme-less)
		String normalized = (rawUri == null) ? "" : rawUri.trim();
		if (normalized.startsWith("falkordb://")) {
			// JFalkorDB understands redis://... URIs.
			normalized = "redis://" + normalized.substring("falkordb://".length());
		}
		else if (!normalized.contains("://")) {
			// Allow scheme-less host:port.
			normalized = "redis://" + normalized;
		}

		URI uri;
		try {
			uri = URI.create(normalized);
		}
		catch (IllegalArgumentException ex) {
			// Avoid leaking credentials by echoing the raw URI.
			throw new IllegalArgumentException("Invalid FalkorDB URI configured in 'spring.data.falkordb.uri'.", ex);
		}

		String host = (uri.getHost() != null) ? uri.getHost() : "localhost";
		int port = (uri.getPort() != -1) ? uri.getPort() : 6379;

		String username = properties.getUsername();
		String password = properties.getPassword();

		String userInfo = uri.getUserInfo();
		if ((username == null || username.isBlank()) && userInfo != null && !userInfo.isBlank()) {
			int idx = userInfo.indexOf(':');
			if (idx >= 0) {
				username = userInfo.substring(0, idx);
				if (password == null) {
					password = userInfo.substring(idx + 1);
				}
			}
			else {
				username = userInfo;
			}
		}

		if (username != null && !username.isBlank()) {
			return new DriverImpl(host, port, username, password != null ? password : "");
		}

		return new DriverImpl(host, port);
	}

	/**
	 * Creates a FalkorDB client bean.
	 * Requires spring.data.falkordb.database to be configured.
	 * @param driver the FalkorDB driver
	 * @param properties the FalkorDB properties
	 * @return configured FalkorDB client
	 */
	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnProperty(prefix = "spring.data.falkordb", name = "database")
	public FalkorDBClient falkorDBClient(Driver driver, FalkorDBProperties properties) {
		return new DefaultFalkorDBClient(driver, properties.getDatabase());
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
