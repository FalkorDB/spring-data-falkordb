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
package com.falkordb.examples.smoke;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InstallationSmokeApplication.class, properties = {
		"spring.data.falkordb.uri=redis://localhost:6379", "spring.data.falkordb.database=spring-data-falkordb-smoke" })
class InstallationSmokeTest {

	@Autowired
	private PersonRepository personRepository;

	@Test
	void startsConnectsSavesAndExecutesCustomQuery() {
		String name = UUID.randomUUID().toString();

		Person saved = personRepository.save(new Person(name));

		assertThat(saved.getId()).isNotNull();
		assertThat(personRepository.findByNameWithCustomQuery(name)).extracting(Person::getName).containsExactly(name);
	}

}
