package com.support.smart_customer_support.security;

import java.sql.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration}")
	private long expiration;

	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secret));
	}

	// Generate JWT token
	public String generateToken(User user) {

		Map<String, Object> claims = new HashMap<>();

		claims.put("userId", user.getId());
		claims.put("role", user.getRole().name());

		return Jwts.builder().claims(claims).subject(user.getEmail()).issuedAt(new Date(expiration))
				.expiration(new Date(System.currentTimeMillis() + expiration)).signWith(getSigningKey()).compact();
	}

	// Extract email from token
	public String extractEmail(String token) {

		return extractAllClaims(token).getSubject();
	}

	// Extract all token claims
	public Claims extractAllClaims(String token) {

		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
	}

	// Validate token against user
	public boolean isTokenValid(String token, User user) {

		String email = extractEmail(token);

		return email.equals(user.getEmail()) && extractAllClaims(token).getExpiration().after(new Date(expiration));
	}
}
