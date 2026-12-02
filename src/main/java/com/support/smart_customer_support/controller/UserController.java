package com.support.smart_customer_support.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.dto.RegisterRequest;
import com.support.smart_customer_support.dto.RegisterResponse;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping("/register")
	public ResponseEntity<RegisterResponse> registerUser(@RequestBody RegisterRequest request) {

		User user = new User();

		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPasswordHash(request.getPassword());
		user.setPhone(request.getPhone());
		user.setRole(User.Role.CUSTOMER);

		User savedUser = userService.registerUser(user);
	    RegisterResponse response = new RegisterResponse();
	    response.setId(savedUser.getId());
	    response.setName(savedUser.getName());
	    response.setEmail(savedUser.getEmail());
	    response.setPhone(savedUser.getPhone());
	    response.setRole(savedUser.getRole());

		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}")
	public String getProfile(@PathVariable Long id) {
		return "Customer Profile: " + id;
	}

	@PutMapping("/{id}")
	public String updateProfile(@PathVariable Long id) {
		return "Customer Updated: " + id;
	}
}
