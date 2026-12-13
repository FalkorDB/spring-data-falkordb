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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.data.falkordb.security.model.Privilege;
import org.springframework.data.falkordb.security.model.PrivilegeResource;
import org.springframework.data.falkordb.security.model.ResourceType;

class ResourcePatternTest {

	@Test
	void shouldParseNodePattern() {
		ResourcePattern p = ResourcePattern.parse("com.acme.Foo");
		assertThat(p.type()).isEqualTo(ResourceType.NODE);
		assertThat(p.labelOrType()).isEqualTo("com.acme.Foo");
		assertThat(p.property()).isNull();
	}

	@Test
	void shouldParsePropertyPatternUsingHashSeparator() {
		ResourcePattern p = ResourcePattern.parse("com.acme.Foo#bar");
		assertThat(p.type()).isEqualTo(ResourceType.PROPERTY);
		assertThat(p.labelOrType()).isEqualTo("com.acme.Foo");
		assertThat(p.property()).isEqualTo("bar");
	}

	@Test
	void shouldParseRelationshipPatternForUppercase() {
		ResourcePattern p = ResourcePattern.parse("KNOWS");
		assertThat(p.type()).isEqualTo(ResourceType.RELATIONSHIP);
		assertThat(p.labelOrType()).isEqualTo("KNOWS");
		assertThat(p.property()).isNull();
	}

	@Test
	void shouldBuildCanonicalResourceStrings() {
		assertThat(PrivilegeResource.toResourceString(ResourceType.NODE, "com.acme.Foo", null))
				.isEqualTo("com.acme.Foo");
		assertThat(PrivilegeResource.toResourceString(ResourceType.RELATIONSHIP, "KNOWS", null))
				.isEqualTo("KNOWS");
		assertThat(PrivilegeResource.toResourceString(ResourceType.PROPERTY, "com.acme.Foo", "bar"))
				.isEqualTo("com.acme.Foo.bar");
	}

	@Test
	void shouldPreferLegacyResourceStringWhenPresent() {
		Privilege p = new Privilege();
		p.setResource("*");
		p.setResourceType(ResourceType.NODE);
		p.setResourceLabel("com.acme.Foo");
		p.setResourceProperty(null);

		assertThat(PrivilegeResource.toResourceString(p)).isEqualTo("*");
	}

	@Test
	void shouldFallbackToTypedFieldsWhenLegacyResourceIsMissing() {
		Privilege p = new Privilege();
		p.setResource(null);
		p.setResourceType(ResourceType.PROPERTY);
		p.setResourceLabel("com.acme.Foo");
		p.setResourceProperty("bar");

		assertThat(PrivilegeResource.toResourceString(p)).isEqualTo("com.acme.Foo.bar");
	}
}
