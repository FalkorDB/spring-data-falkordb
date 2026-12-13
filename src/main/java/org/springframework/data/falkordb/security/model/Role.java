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

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import org.apiguardian.api.API;

import org.springframework.data.annotation.Id;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.core.schema.Relationship;

/**
 * Security role node stored in FalkorDB.
 */
@Node("_Security_Role")
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public class Role {

	@Id
	private Long id;

	private String name;

	private String description;

	private boolean immutable;

	private Instant createdAt = Instant.now();

	@Relationship(type = "INHERITS_FROM", direction = Relationship.Direction.OUTGOING)
	private Set<Role> parentRoles = new HashSet<>();

	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isImmutable() {
		return this.immutable;
	}

	public void setImmutable(boolean immutable) {
		this.immutable = immutable;
	}

	public Instant getCreatedAt() {
		return this.createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Set<Role> getParentRoles() {
		return this.parentRoles;
	}

	public void setParentRoles(Set<Role> parentRoles) {
		this.parentRoles = parentRoles;
	}

}
