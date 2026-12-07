package com.support.smart_customer_support.service.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.exception.BadRequestException;
import com.support.smart_customer_support.exception.ResourceNotFoundException;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.UserService;
@Service
public class UserServiceImpl implements UserService{

	private final UserRepo userRepo;
	private final  PasswordEncoder passwordEncoder;
	public UserServiceImpl(UserRepo userRepo, PasswordEncoder passwordEncoder) {
		super();
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
	}
	@Override
	public User registerUser(User user) {
		if (userRepo.findByEmail(user.getEmail()).isPresent()) {
		    throw new BadRequestException("Email already registered");
		}
		user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
		return userRepo.save(user);
	}
	@Override
	public List<User> getAllUsers() {
		return userRepo.findAll();
	}
	@Override
	public User getUserById(Long id) {
		return userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("user not found with Id:"+id));
	}
	@Override
	public User getUserByEmail(String email) {
		return userRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("user not found with this mail:"+email));
	}
	
	
}
