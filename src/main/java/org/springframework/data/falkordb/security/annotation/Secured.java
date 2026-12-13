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

package org.springframework.data.falkordb.security.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.apiguardian.api.API;

/**
 * Declares RBAC metadata on an aggregate root or entity type.
 */
@Documented
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public @interface Secured {

	/**
	 * Roles that can read instances of this type.
	 */
	String[] read() default {};

	/**
	 * Roles that can write (update) instances of this type.
	 */
	String[] write() default {};

	/**
	 * Roles that can create instances of this type.
	 */
	String[] create() default {};

	/**
	 * Roles that can delete instances of this type.
	 */
	String[] delete() default {};

	/**
	 * Denied properties for read operations.
	 */
	DenyProperty[] denyReadProperties() default {};

	/**
	 * Denied properties for write operations.
	 */
	DenyProperty[] denyWriteProperties() default {};

}
