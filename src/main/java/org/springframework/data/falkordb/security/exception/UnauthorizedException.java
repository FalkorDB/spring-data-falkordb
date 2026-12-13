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

package org.springframework.data.falkordb.security.exception;

import org.apiguardian.api.API;

/**
 * Exception thrown when a user is not authenticated or their authentication is invalid.
 * This is typically thrown when attempting to perform admin operations without the required role.
 *
 * @author FalkorDB Team
 * @since 1.0
 */
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public class UnauthorizedException extends SecurityException {

	public UnauthorizedException(String message) {
		super(message);
	}

	public UnauthorizedException(String message, Throwable cause) {
		super(message, cause);
	}

}
