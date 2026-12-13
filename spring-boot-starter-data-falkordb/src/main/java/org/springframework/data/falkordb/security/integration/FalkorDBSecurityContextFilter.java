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

package org.springframework.data.falkordb.security.integration;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apiguardian.api.API;

import org.springframework.data.falkordb.security.context.FalkorSecurityContext;
import org.springframework.data.falkordb.security.context.FalkorSecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Servlet filter that populates {@link FalkorSecurityContextHolder} from the
 * current Spring Security {@link Authentication} on each request using
 * {@link AuthenticationFalkorSecurityContextAdapter}.
 *
 * This filter is not automatically registered in the Spring Security filter chain;
 * applications should register it explicitly, for example:
 *
 * <pre>
 * http.addFilterAfter(falkorDBSecurityContextFilter, SecurityContextPersistenceFilter.class);
 * </pre>
 */
@API(status = API.Status.EXPERIMENTAL, since = "1.0")
public class FalkorDBSecurityContextFilter extends OncePerRequestFilter {

	private final AuthenticationFalkorSecurityContextAdapter adapter;

	public FalkorDBSecurityContextFilter(AuthenticationFalkorSecurityContextAdapter adapter) {
		this.adapter = adapter;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			FalkorSecurityContext ctx = this.adapter.fromAuthentication(authentication);
			if (ctx != null) {
				FalkorSecurityContextHolder.setContext(ctx);
			}
			filterChain.doFilter(request, response);
		}
		finally {
			FalkorSecurityContextHolder.clearContext();
		}
	}

}