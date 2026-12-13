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

package org.springframework.boot.autoconfigure.data.falkordb.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for FalkorDB RBAC security features.
 *
 * @author FalkorDB Team
 * @since 1.0
 */
@ConfigurationProperties(prefix = "spring.data.falkordb.security")
public class FalkorDBSecurityProperties {

	/**
	 * Whether to enable RBAC security features.
	 */
	private boolean enabled = false;

	/**
	 * Name of the admin role required for RBAC management operations.
	 */
	private String adminRole = "admin";

	/**
	 * Default role assigned to all users.
	 */
	private String defaultRole = "PUBLIC";

	/**
	 * Whether to enable audit logging of security events.
	 */
	private boolean auditEnabled = true;

	/**
	 * Whether to enable query rewriting for row-level security.
	 */
	private boolean queryRewriteEnabled = false;

	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getAdminRole() {
		return this.adminRole;
	}

	public void setAdminRole(String adminRole) {
		this.adminRole = adminRole;
	}

	public String getDefaultRole() {
		return this.defaultRole;
	}

	public void setDefaultRole(String defaultRole) {
		this.defaultRole = defaultRole;
	}

	public boolean isAuditEnabled() {
		return this.auditEnabled;
	}

	public void setAuditEnabled(boolean auditEnabled) {
		this.auditEnabled = auditEnabled;
	}

	public boolean isQueryRewriteEnabled() {
		return this.queryRewriteEnabled;
	}

	public void setQueryRewriteEnabled(boolean queryRewriteEnabled) {
		this.queryRewriteEnabled = queryRewriteEnabled;
	}

}
