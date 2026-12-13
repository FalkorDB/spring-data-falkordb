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

package org.springframework.data.falkordb.examples;

/**
 * Example enum representing different types of employment.
 * 
 * This enum demonstrates Spring Data FalkorDB's automatic enum conversion:
 * - When saving: JobType.FULL_TIME is stored as the string "FULL_TIME"
 * - When reading: The string "FULL_TIME" is converted back to JobType.FULL_TIME
 * 
 * This behavior is compatible with Spring Data Neo4j's enum handling.
 *
 * @author FalkorDB
 * @since 1.0
 */
public enum JobType {
	/**
	 * Full-time employment.
	 */
	FULL_TIME,
	
	/**
	 * Part-time employment.
	 */
	PART_TIME,
	
	/**
	 * Contract-based employment.
	 */
	CONTRACT,
	
	/**
	 * Internship position.
	 */
	INTERN,
	
	/**
	 * Freelance/consultant work.
	 */
	FREELANCE
}
