package com.support.smart_customer_support.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.dto.AuthRequest;
import com.support.smart_customer_support.dto.AuthResponse;
import com.support.smart_customer_support.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	
	public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}
	
	

	@PostMapping("/login")
	public ResponseEntity<AuthResponse>  login(@RequestBody AuthRequest request) {
		AuthResponse response = authService.login(request);
		
		return ResponseEntity.ok(response);
	}
}
