package org.springframework.boot.autoconfigure.data.falkordb;

import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for FalkorDB.
 *
 * <p>
 * {@code spring.data.falkordb.database} is required. Without it the auto-configuration
 * still creates a {@link com.falkordb.Driver}, but does not create
 * {@link org.springframework.data.falkordb.core.FalkorDBClient} /
 * {@link org.springframework.data.falkordb.core.FalkorDBTemplate}.
 *
 * <p>
 * Credentials may be supplied either in the URI
 * ({@code falkordb://user:pass@host:port}) or via the dedicated
 * {@code username}/{@code password} properties (property values win when set).
 *
 * @author Shahar Biron
 * @since 1.0
 */
@ConfigurationProperties(prefix = "spring.data.falkordb")
@Validated
public class FalkorDBProperties {

	/**
	 * FalkorDB server URI. Default is falkordb://localhost:6379.
	 * Supported schemes: {@code falkordb://}, {@code redis://}, or scheme-less {@code host:port}.
	 */
	private String uri = "falkordb://localhost:6379";

	/**
	 * FalkorDB database/graph name (required for client and template beans).
	 */
	@NotBlank(message = "spring.data.falkordb.database must be configured")
	private String database;

	/**
	 * Optional ACL username. When set, overrides any username embedded in {@link #uri}.
	 */
	private String username;

	/**
	 * Optional password. Used with {@link #username}, or with a username taken from {@link #uri}.
	 */
	private String password;

	public String getUri() {
		return this.uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getDatabase() {
		return this.database;
	}

	public void setDatabase(String database) {
		this.database = database;
	}

	public String getUsername() {
		return this.username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return this.password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
