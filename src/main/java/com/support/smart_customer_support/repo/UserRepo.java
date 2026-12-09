package com.support.smart_customer_support.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.support.smart_customer_support.entity.User;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email);

	// Total users for each role
	long countByRole(User.Role role);

	// Active users for each role
	long CountByRoleAndActiveTrue(User.Role role);
}
