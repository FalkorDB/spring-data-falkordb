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

package org.springframework.data.falkordb.security.model;

import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

/**
 * Utility for converting typed privilege resources into canonical resource strings.
 */
public final class PrivilegeResource {

	private PrivilegeResource() {
	}

	/**
	 * Canonical string representation used by {@code FalkorSecurityContext.can(action, resource)}.
	 */
	public static String toResourceString(ResourceType type, String resourceLabel, @Nullable String resourceProperty) {
		if (type == null) {
			return resourceLabel;
		}
		if (!StringUtils.hasText(resourceLabel)) {
			return null;
		}
		return switch (type) {
			case NODE, RELATIONSHIP -> resourceLabel;
			case PROPERTY -> StringUtils.hasText(resourceProperty) ? resourceLabel + "." + resourceProperty : resourceLabel;
		};
	}

	@Nullable
	public static String toResourceString(Privilege privilege) {
		if (privilege == null) {
			return null;
		}
		if (StringUtils.hasText(privilege.getResource())) {
			return privilege.getResource();
		}
		return toResourceString(privilege.getResourceType(), privilege.getResourceLabel(), privilege.getResourceProperty());
	}
}
