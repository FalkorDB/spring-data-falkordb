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

import java.net.URI;

/**
 * Resolved host/port/credentials used to construct a FalkorDB {@code Driver}.
 *
 * <p>
 * Dedicated {@code username}/{@code password} properties override the corresponding URI
 * user-info fields independently. A password-only configuration uses Redis ACL user
 * {@code default}.
 *
 * @author Shahar Biron
 */
final class FalkorDBConnectionSettings {

	static final String DEFAULT_ACL_USERNAME = "default";

	private final String host;

	private final int port;

	private final String username;

	private final String password;

	private final boolean authenticated;

	private FalkorDBConnectionSettings(String host, int port, String username, String password, boolean authenticated) {
		this.host = host;
		this.port = port;
		this.username = username;
		this.password = password;
		this.authenticated = authenticated;
	}

	static FalkorDBConnectionSettings from(FalkorDBProperties properties) {
		String rawUri = properties.getUri();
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

		String propertyUsername = blankToNull(properties.getUsername());
		String propertyPassword = properties.getPassword(); // may be intentionally empty

		String uriUsername = null;
		String uriPassword = null;
		String userInfo = uri.getUserInfo();
		if (userInfo != null && !userInfo.isBlank()) {
			int idx = userInfo.indexOf(':');
			if (idx >= 0) {
				uriUsername = blankToNull(userInfo.substring(0, idx));
				uriPassword = userInfo.substring(idx + 1);
			}
			else {
				uriUsername = blankToNull(userInfo);
			}
		}

		// Property values override the matching URI field independently.
		String username = (propertyUsername != null) ? propertyUsername : uriUsername;
		String password = (propertyPassword != null) ? propertyPassword : uriPassword;

		boolean hasUsername = username != null && !username.isBlank();
		boolean hasPassword = password != null; // empty string still means "password set"

		if (!hasUsername && !hasPassword) {
			return new FalkorDBConnectionSettings(host, port, null, null, false);
		}

		if (!hasUsername) {
			// Redis/FalkorDB requirepass / password-only ACL uses the default user.
			username = DEFAULT_ACL_USERNAME;
		}
		if (password == null) {
			password = "";
		}

		return new FalkorDBConnectionSettings(host, port, username, password, true);
	}

	String host() {
		return this.host;
	}

	int port() {
		return this.port;
	}

	String username() {
		return this.username;
	}

	String password() {
		return this.password;
	}

	boolean authenticated() {
		return this.authenticated;
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value;
	}

}
