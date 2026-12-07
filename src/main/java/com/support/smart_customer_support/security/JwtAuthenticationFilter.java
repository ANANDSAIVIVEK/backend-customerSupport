
package com.support.smart_customer_support.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.support.smart_customer_support.dto.ApiErrorResponse;
import com.support.smart_customer_support.entity.User;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;
	private final ObjectMapper objectMapper;

	public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService,
			ObjectMapper objectMapper) {

		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
		this.objectMapper = objectMapper;
	}

	// Skip JWT validation for public endpoints
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

		String path = request.getServletPath();

		return path.equals("/api/users/register") || path.equals("/api/auth/login");
	}

	// Common JSON error response
	private void writeErrorResponse(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
			String message) throws IOException {

		ApiErrorResponse error = new ApiErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
				message, request.getRequestURI());

		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");

		objectMapper.writeValue(response.getOutputStream(), error);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		final String authHeader = request.getHeader("Authorization");

		// No Bearer token: Spring Security handles protected endpoints
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {

			filterChain.doFilter(request, response);
			return;
		}

		final String jwtToken = authHeader.substring(7);

		try {

			String email = jwtService.extractEmail(jwtToken);

			if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				User user = userDetailsService.getUserByEmail(email);

				// Reject inactive accounts
				if (!Boolean.TRUE.equals(user.getActive())) {

					SecurityContextHolder.clearContext();

					writeErrorResponse(request, response, HttpStatus.FORBIDDEN, "Your account is inactive");

					return;
				}

				// Validate JWT
				if (!jwtService.isTokenValid(jwtToken, user)) {

					SecurityContextHolder.clearContext();

					writeErrorResponse(request, response, HttpStatus.UNAUTHORIZED, "Invalid or expired JWT token");

					return;
				}

				UserDetails userDetails = userDetailsService.loadUserByUsername(email);

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
						userDetails, null, userDetails.getAuthorities());

				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

				SecurityContextHolder.getContext().setAuthentication(authentication);
			}

		} catch (JwtException | IllegalArgumentException ex) {

			SecurityContextHolder.clearContext();

			writeErrorResponse(request, response, HttpStatus.UNAUTHORIZED, "Invalid or expired JWT token");

			return;

		} catch (UsernameNotFoundException ex) {

			SecurityContextHolder.clearContext();

			writeErrorResponse(request, response, HttpStatus.UNAUTHORIZED, "User not found");

			return;
		}

		filterChain.doFilter(request, response);
	}
}
