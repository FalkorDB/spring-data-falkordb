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

package org.springframework.data.falkordb.security.policy;

import org.apiguardian.api.API;

import org.springframework.data.falkordb.security.manager.RBACManager;
import org.springframework.data.falkordb.security.model.Action;
import org.springframework.data.falkordb.security.model.Privilege;
import org.springframework.data.falkordb.security.model.ResourceType;
import org.springframework.util.Assert;

/**
 * Declarative RBAC policy DSL similar to the Python implementation.
 *
 * This class delegates to {@link RBACManager} so that admin checks are enforced
 * consistently.
 */
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public class SecurityPolicy {

	private final RBACManager rbac;

	public SecurityPolicy(RBACManager rbac) {
		Assert.notNull(rbac, "rbac must not be null");
		this.rbac = rbac;
	}

	public Privilege grant(Action action, String resourcePattern, String toRole) {
		ResourcePattern parsed = ResourcePattern.parse(resourcePattern);
		return this.rbac.grantPrivilege(toRole, action, parsed.type(), parsed.labelOrType(), parsed.property());
	}

	public Privilege deny(Action action, String resourcePattern, String toRole) {
		ResourcePattern parsed = ResourcePattern.parse(resourcePattern);
		return this.rbac.denyPrivilege(toRole, action, parsed.type(), parsed.labelOrType(), parsed.property());
	}

	public void revoke(Action action, String resourcePattern, String fromRole) {
		ResourcePattern parsed = ResourcePattern.parse(resourcePattern);
		this.rbac.revokePrivilege(fromRole, action, parsed.type(), parsed.labelOrType(), parsed.property());
	}

	public Privilege grant(Action action, Class<?> entityType, String toRole) {
		Assert.notNull(entityType, "entityType must not be null");
		return this.rbac.grantPrivilege(toRole, action, ResourceType.NODE, entityType.getName(), null);
	}

	public Privilege grantProperty(Action action, Class<?> entityType, String property, String toRole) {
		Assert.notNull(entityType, "entityType must not be null");
		Assert.hasText(property, "property must not be empty");
		return this.rbac.grantPrivilege(toRole, action, ResourceType.PROPERTY, entityType.getName(), property);
	}

	public Privilege deny(Action action, Class<?> entityType, String toRole) {
		Assert.notNull(entityType, "entityType must not be null");
		return this.rbac.denyPrivilege(toRole, action, ResourceType.NODE, entityType.getName(), null);
	}

	public Privilege denyProperty(Action action, Class<?> entityType, String property, String toRole) {
		Assert.notNull(entityType, "entityType must not be null");
		Assert.hasText(property, "property must not be empty");
		return this.rbac.denyPrivilege(toRole, action, ResourceType.PROPERTY, entityType.getName(), property);
	}
}
