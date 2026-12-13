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

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.falkordb.core.FalkorDBTemplate;
import org.springframework.data.falkordb.security.audit.AuditLogger;
import org.springframework.data.falkordb.security.manager.RBACManager;
import org.springframework.data.falkordb.security.session.FalkorDBSecuritySession;

/**
 * Auto-configuration for FalkorDB RBAC security features.
 *
 * @author FalkorDB Team
 * @since 1.0
 */
@AutoConfiguration
@ConditionalOnClass(FalkorDBTemplate.class)
@ConditionalOnProperty(prefix = "spring.data.falkordb.security", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(FalkorDBSecurityProperties.class)
public class FalkorDBSecurityAutoConfiguration {

	/**
	 * Creates an AuditLogger bean if audit logging is enabled.
	 *
	 * @param template the FalkorDB template
	 * @param properties security properties
	 * @return audit logger instance
	 */
	@Bean
	@ConditionalOnProperty(prefix = "spring.data.falkordb.security", name = "audit-enabled", havingValue = "true",
			matchIfMissing = true)
	public AuditLogger auditLogger(FalkorDBTemplate template, FalkorDBSecurityProperties properties) {
		return new AuditLogger(template);
	}

	/**
	 * Creates an RBACManager bean for admin operations.
	 *
	 * @param template the FalkorDB template
	 * @param properties security properties
	 * @return RBAC manager instance
	 */
	@Bean
	public RBACManager rbacManager(FalkorDBTemplate template, FalkorDBSecurityProperties properties) {
		return new RBACManager(template, properties.getAdminRole());
	}

	/**
	 * Creates a FalkorDBSecuritySession bean for context management.
	 *
	 * @param template the FalkorDB template
	 * @param properties security properties
	 * @return security session instance
	 */
	@Bean
	public FalkorDBSecuritySession falkorDBSecuritySession(FalkorDBTemplate template,
			FalkorDBSecurityProperties properties) {
		return new FalkorDBSecuritySession(template, properties.getAdminRole(), properties.getDefaultRole());
	}

}
