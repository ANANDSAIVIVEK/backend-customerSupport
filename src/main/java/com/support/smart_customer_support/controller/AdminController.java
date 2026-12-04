package com.support.smart_customer_support.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.dto.RegisterRequest;
import com.support.smart_customer_support.dto.RegisterResponse;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.service.UserService;

@RestController
@RequestMapping("/api/admin/users")
public class AdminController {
private final UserService userService;

public AdminController(UserService userService) {
	this.userService = userService;
}

//create ADMIN
@PostMapping("/admin")
public ResponseEntity<RegisterResponse> createAdmin(@RequestBody RegisterRequest request){
	User user = createUser(request, User.Role.ADMIN);
	return ResponseEntity.status(HttpStatus.CREATED).body(createResponse(user));
}

//Create AGENT account
@PostMapping("/agent")
public ResponseEntity<RegisterResponse> createAgent(@RequestBody RegisterRequest request) {

	User user = createUser(request, User.Role.AGENT);

	return ResponseEntity.status(HttpStatus.CREATED).body(createResponse(user));
}

//Create user with server-controlled role
private User createUser(RegisterRequest request, User.Role role) {

	User user = new User();

	user.setName(request.getName());
	user.setEmail(request.getEmail());
	user.setPasswordHash(request.getPassword());
	user.setPhone(request.getPhone());
	user.setRole(role);

	return userService.registerUser(user);
}
// Return safe user details without password
private RegisterResponse createResponse(User user) {

    RegisterResponse response = new RegisterResponse();

    response.setId(user.getId());
    response.setName(user.getName());
    response.setEmail(user.getEmail());
    response.setPhone(user.getPhone());
    response.setRole(user.getRole());

    return response;
}

}
