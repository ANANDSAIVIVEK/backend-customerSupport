
package com.support.smart_customer_support.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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

	public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
	}

	// Skip JWT validation for public endpoints
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getServletPath();

		return path.equals("/api/users/register") || path.equals("/api/auth/login");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		final String authHeader = request.getHeader("Authorization");

		// No Bearer token: continue; protected endpoints are handled by SecurityConfig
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
					response.setStatus(HttpServletResponse.SC_FORBIDDEN);
					response.setContentType("application/json");
					response.setCharacterEncoding("UTF-8");
					response.getWriter()
							.write("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Your account is inactive\"}");
					return;
				}

				UserDetails userDetails = userDetailsService.loadUserByUsername(email);

				if (!jwtService.isTokenValid(jwtToken, user)) {
					response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");
					return;
				}

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
						userDetails, null, userDetails.getAuthorities());

				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

				SecurityContextHolder.getContext().setAuthentication(authentication);
			}

		} catch (JwtException | IllegalArgumentException ex) {
			SecurityContextHolder.clearContext();
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");
			return;

		} catch (UsernameNotFoundException ex) {
			SecurityContextHolder.clearContext();
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not found");
			return;
		}

		filterChain.doFilter(request, response);
	}
}
