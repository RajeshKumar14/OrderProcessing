package com.kpmg.PaymentService.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class InternalTokenAuthFilter extends OncePerRequestFilter {
	
	private static final Logger log = LoggerFactory.getLogger(InternalTokenAuthFilter.class);


	public static final String INTERNAL_TOKEN_HEADER = "x-internal-token";

	@Value("${security.internal.token}")
	private String expectedInternalToken;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest httpServletRequest) {
		String path = httpServletRequest.getRequestURI();
		return path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") || path.startsWith("/actuator")
				|| path.startsWith("/h2-console");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String providedToken = request.getHeader(INTERNAL_TOKEN_HEADER);

		if (providedToken == null || providedToken.isBlank()) {
			errorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Missing X-Internal token header");
			return;
		}
		if (!expectedInternalToken.equals(providedToken)) {
			errorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid X-Internal token");
			return;
		}

		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken("Internal-service", null,
				List.of(new SimpleGrantedAuthority("INTERNAL_ROLE")));

		SecurityContextHolder.getContext().setAuthentication(auth);

		filterChain.doFilter(request, response);
	}

	private void errorResponse(HttpServletResponse response, int status, String message) throws IOException {
		response.setStatus(status);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");

		response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + message + "\"}");
	}
}
