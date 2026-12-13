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

package org.springframework.data.falkordb.core.mapping;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.falkordb.core.schema.Id;
import org.springframework.data.falkordb.core.schema.Interned;
import org.springframework.data.falkordb.core.schema.Node;
import org.springframework.data.mapping.model.EntityInstantiators;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for {@link Interned} annotation functionality.
 *
 * @author Shahar Biron (FalkorDB)
 * @since 1.0
 */
class InternedAnnotationTest {

	private DefaultFalkorDBMappingContext mappingContext;
	private DefaultFalkorDBEntityConverter entityConverter;

	@BeforeEach
	void setUp() {
		mappingContext = new DefaultFalkorDBMappingContext();
		entityConverter = new DefaultFalkorDBEntityConverter(mappingContext, new EntityInstantiators());
	}

	@Test
	void shouldMarkPropertyAsInterned() {
		// Given
		FalkorDBPersistentEntity<?> entity = mappingContext.getRequiredPersistentEntity(TestEntity.class);
		FalkorDBPersistentProperty statusProperty = entity.getRequiredPersistentProperty("status");
		FalkorDBPersistentProperty nameProperty = entity.getRequiredPersistentProperty("name");

		// Then
		assertThat(statusProperty.isInterned()).isTrue();
		assertThat(nameProperty.isInterned()).isFalse();
	}

	@Test
	void shouldConvertInternedPropertyToInternedValue() {
		// Given
		TestEntity testEntity = new TestEntity();
		testEntity.id = "123";
		testEntity.name = "John Doe";
		testEntity.status = "ACTIVE";

		Map<String, Object> properties = new HashMap<>();

		// When
		entityConverter.write(testEntity, properties);

		// Then
		assertThat(properties).containsKey("status");
		assertThat(properties).containsKey("name");
		
		// Status should be wrapped in InternedValue
		assertThat(properties.get("status"))
			.isInstanceOf(DefaultFalkorDBEntityConverter.InternedValue.class);
		
		DefaultFalkorDBEntityConverter.InternedValue internedValue = 
			(DefaultFalkorDBEntityConverter.InternedValue) properties.get("status");
		assertThat(internedValue.getValue()).isEqualTo("ACTIVE");
		
		// Name should be a regular string
		assertThat(properties.get("name")).isInstanceOf(String.class);
		assertThat(properties.get("name")).isEqualTo("John Doe");
	}

	@Test
	void shouldEscapeSingleQuotesInInternedValue() {
		// Given
		TestEntity testEntity = new TestEntity();
		testEntity.id = "123";
		testEntity.name = "John Doe";
		testEntity.status = "O'Brien's status"; // Contains single quotes

		Map<String, Object> properties = new HashMap<>();

		// When
		entityConverter.write(testEntity, properties);

		// Then
		assertThat(properties.get("status"))
			.isInstanceOf(DefaultFalkorDBEntityConverter.InternedValue.class);
		
		DefaultFalkorDBEntityConverter.InternedValue internedValue = 
			(DefaultFalkorDBEntityConverter.InternedValue) properties.get("status");
		
		// Single quotes should be escaped
		assertThat(internedValue.getValue()).isEqualTo("O\\'Brien\\'s status");
	}

	@Test
	void shouldEscapeBackslashesAndSingleQuotesInInternedValue() {
		// Given
		TestEntity testEntity = new TestEntity();
		testEntity.id = "123";
		testEntity.name = "John Doe";
		testEntity.status = "test\\value"; // Contains backslash

		Map<String, Object> properties = new HashMap<>();

		// When
		entityConverter.write(testEntity, properties);

		// Then
		DefaultFalkorDBEntityConverter.InternedValue internedValue = 
			(DefaultFalkorDBEntityConverter.InternedValue) properties.get("status");
		
		// Backslashes should be escaped first (doubled)
		assertThat(internedValue.getValue()).isEqualTo("test\\\\value");
	}

	@Test
	void shouldEscapeBothBackslashesAndQuotesInInternedValue() {
		// Given
		TestEntity testEntity = new TestEntity();
		testEntity.id = "123";
		testEntity.name = "John Doe";
		testEntity.status = "path\\to\\'file'"; // Contains both backslashes and quotes

		Map<String, Object> properties = new HashMap<>();

		// When
		entityConverter.write(testEntity, properties);

		// Then
		DefaultFalkorDBEntityConverter.InternedValue internedValue = 
			(DefaultFalkorDBEntityConverter.InternedValue) properties.get("status");
		
		// Backslashes escaped first (doubled), then quotes escaped
		// Input: path\to\'file' -> Escape \: path\\to\\'file' -> Escape ': path\\to\\\'file\'
		assertThat(internedValue.getValue()).isEqualTo("path\\\\to\\\\\\'file\\'");
	}

	@Node("TestEntity")
	static class TestEntity {
		@Id
		String id;

		String name;

		@Interned
		String status;
	}
}
