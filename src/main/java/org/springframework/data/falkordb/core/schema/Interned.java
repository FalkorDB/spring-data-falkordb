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

package org.springframework.data.falkordb.core.schema;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.apiguardian.api.API;

/**
 * Annotation to mark a string property as low-cardinality, which will cause
 * FalkorDB's {@code intern()} function to be applied when writing the value
 * to the database. This helps FalkorDB optimize storage by keeping only a
 * single copy of frequently repeated string values.
 * <p>
 * This annotation is useful for properties like categories, status codes,
 * country codes, or any other string field with a limited set of possible values.
 * <p>
 * Example usage:
 * <pre>
 * {@code
 * @Node("User")
 * public class User {
 *     @Id
 *     private String id;
 *     
 *     @Interned
 *     private String status; // e.g., "ACTIVE", "INACTIVE", "PENDING"
 *     
 *     @Interned
 *     private String country; // e.g., "US", "UK", "CA"
 * }
 * }
 * </pre>
 *
 * @author Shahar Biron (FalkorDB)
 * @since 1.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.ANNOTATION_TYPE })
@Documented
@API(status = API.Status.STABLE, since = "1.0")
public @interface Interned {

}
