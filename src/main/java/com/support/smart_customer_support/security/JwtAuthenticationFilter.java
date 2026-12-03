package com.support.smart_customer_support.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.support.smart_customer_support.entity.User;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;

	public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService customUserDetailsService) {
		super();
		this.jwtService = jwtService;
		this.userDetailsService = customUserDetailsService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		final String authHeader = request.getHeader("Authorization");

		// Check whether Authorization header contains Bearer token
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}
		final String jwtToken = authHeader.substring(7);

		try {
			// Extract email from JWT
			String email = jwtService.extractEmail(jwtToken);

			// Authenticate only if user is not already authenticated
			if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				User user = userDetailsService.getUserByEmail(email);

				// Check whether the account is active
				if (!Boolean.TRUE.equals(user.getActive())) {
					response.setStatus(HttpServletResponse.SC_FORBIDDEN);
					response.setContentType("application/json");
					response.setCharacterEncoding("UTF-8");

					response.getWriter().write(
					    "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Your account is inactive\"}"
					);

					return;
				}

				// Load user from database
				UserDetails userDetails = userDetailsService.loadUserByUsername(email);

				// Validate token
				if (jwtService.isTokenValid(jwtToken, user)) {

					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					// Store authentication in SecurityContext
					SecurityContextHolder.getContext().setAuthentication(authentication);

				}
			}

		} catch (JwtException | IllegalArgumentException ex) {
			SecurityContextHolder.clearContext();
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");
			return;
		} catch (org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
			SecurityContextHolder.clearContext();
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not found");
			return;
		}
		filterChain.doFilter(request, response);

	}
}