package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.entity.User;

public interface UserService {
	

	User registerUser(User user);

	List<User> getAllUsers();

	User getUserById(Long id);

	User getUserByEmail(String email);
	
}
