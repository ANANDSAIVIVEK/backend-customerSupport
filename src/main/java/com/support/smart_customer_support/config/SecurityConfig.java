
package com.support.smart_customer_support.config;

import java.time.LocalDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.support.smart_customer_support.dto.ApiErrorResponse;
import com.support.smart_customer_support.security.JwtAuthenticationFilter;

import tools.jackson.databind.ObjectMapper;
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;

	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
	}

	// 401 - Not authenticated
	@Bean
	public AuthenticationEntryPoint authenticationEntryPoint(ObjectMapper objectMapper) {

		return (request, response, authException) -> {

			ApiErrorResponse error = new ApiErrorResponse(LocalDateTime.now(), HttpStatus.UNAUTHORIZED.value(),
					HttpStatus.UNAUTHORIZED.getReasonPhrase(),
					"Authentication is required. Please provide a valid JWT token.", request.getRequestURI());

			response.setStatus(HttpStatus.UNAUTHORIZED.value());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.setCharacterEncoding("UTF-8");

			objectMapper.writeValue(response.getOutputStream(), error);
		};
	}

	// 403 - Authenticated but not authorized
	@Bean
	public AccessDeniedHandler accessDeniedHandler(ObjectMapper objectMapper) {

		return (request, response, accessDeniedException) -> {

			ApiErrorResponse error = new ApiErrorResponse(LocalDateTime.now(), HttpStatus.FORBIDDEN.value(),
					HttpStatus.FORBIDDEN.getReasonPhrase(), "You do not have permission to access this resource.",
					request.getRequestURI());

			response.setStatus(HttpStatus.FORBIDDEN.value());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.setCharacterEncoding("UTF-8");

			objectMapper.writeValue(response.getOutputStream(), error);
		};
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationEntryPoint authenticationEntryPoint,
			AccessDeniedHandler accessDeniedHandler) throws Exception {

		http.csrf(csrf -> csrf.disable())

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.exceptionHandling(exception -> exception.authenticationEntryPoint(authenticationEntryPoint)
						.accessDeniedHandler(accessDeniedHandler))

				.authorizeHttpRequests(auth -> {

					// Public endpoints
					auth.requestMatchers("/api/users/register", "/api/auth/login").permitAll();

					// Admin-only user management
					auth.requestMatchers("/api/admin/**").hasRole("ADMIN");

					// Admin-only category management
					auth.requestMatchers("/api/categories/**").hasRole("ADMIN");

					// All remaining endpoints require authentication
					auth.anyRequest().authenticated();
				});

		http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {

		return configuration.getAuthenticationManager();
	}
}
