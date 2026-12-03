package com.support.smart_customer_support.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.repo.UserRepo;

@Service
public class CustomUserDetailsService implements UserDetailsService{

//	Find users by email.
//	Retrieve their BCrypt password hash.
//	Load their role (CUSTOMER, AGENT, or ADMIN).
//	Check whether their account is active.
	
	private final UserRepo userRepo;

	public CustomUserDetailsService(UserRepo userRepo) {
		super();
		this.userRepo = userRepo;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepo.findByEmail(username).orElseThrow(() ->  new UsernameNotFoundException("User not found"));
		 return org.springframework.security.core.userdetails.User
	                .withUsername(user.getEmail())
	                .password(user.getPasswordHash())
	                .roles(user.getRole().name())
	                .disabled(!Boolean.TRUE.equals(user.getActive()))
	                .build();
	}
	
	public User getUserByEmail(String email) {
	    return userRepo.findByEmail(email)
	            .orElseThrow(() ->
	                new org.springframework.security.core.userdetails.UsernameNotFoundException(
	                    "User not found"
	                ));
	}
	
	
	
}
