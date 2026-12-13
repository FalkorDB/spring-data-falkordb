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

package org.springframework.data.falkordb.integration;

import org.springframework.data.annotation.Id;
import org.springframework.data.falkordb.core.schema.GeneratedValue;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.falkordb.security.annotation.RowLevelSecurity;

/**
 * Entity used for row-level security integration test.
 */
@Node("SecureDocument")
@RowLevelSecurity(filter = "owner == principal.username")
public class RlsDocument {

	@Id
	@GeneratedValue
	private Long id;

	private String title;

	private String owner;

	public RlsDocument() {
	}

	public RlsDocument(Long id, String title, String owner) {
		this.id = id;
		this.title = title;
		this.owner = owner;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}
}
