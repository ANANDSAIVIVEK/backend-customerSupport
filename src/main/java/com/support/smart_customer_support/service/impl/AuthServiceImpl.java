package com.support.smart_customer_support.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.support.smart_customer_support.dto.AuthRequest;
import com.support.smart_customer_support.dto.AuthResponse;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.exception.BadRequestException;
import com.support.smart_customer_support.exception.ForbiddenException;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.security.JwtService;
import com.support.smart_customer_support.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService{
	private final UserRepo userRepo;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthServiceImpl(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
		super();
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	
	
	@Override
	public AuthResponse login(AuthRequest request) {
		// Find user using email
		User user = userRepo.findByEmail(request.getEmail()).orElseThrow(() -> new BadRequestException("Invalid emil or password"));
		// Check whether account is active
		if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ForbiddenException("Account is inactive");
        }
		// Verify password using BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }
        
        String token = jwtService.generateToken(user);
        
     // Prepare response
        AuthResponse response = new AuthResponse();
        response.setMessage("Login successful");
        response.setUserId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setToken(token);

		return response;
	}

	
}
