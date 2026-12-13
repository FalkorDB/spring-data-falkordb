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

package org.springframework.data.falkordb.security.context;

import org.apiguardian.api.API;

/**
 * Thread-local holder for {@link FalkorSecurityContext}.
 */
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public final class FalkorSecurityContextHolder {

	@FunctionalInterface
	public interface Scope extends AutoCloseable {
		@Override
		void close();
	}

	private static final ThreadLocal<FalkorSecurityContext> CONTEXT = new ThreadLocal<>();

	private FalkorSecurityContextHolder() {
	}

	public static FalkorSecurityContext getContext() {
		return CONTEXT.get();
	}

	public static void setContext(FalkorSecurityContext context) {
		CONTEXT.set(context);
	}

	public static void clearContext() {
		CONTEXT.remove();
	}

	/**
	 * Set the given context for the current thread and return a scope that restores
	 * the previous context when closed.
	 */
	public static Scope withContext(FalkorSecurityContext context) {
		final FalkorSecurityContext previous = getContext();
		setContext(context);
		return () -> {
			if (previous == null) {
				clearContext();
			}
			else {
				setContext(previous);
			}
		};
	}

}
