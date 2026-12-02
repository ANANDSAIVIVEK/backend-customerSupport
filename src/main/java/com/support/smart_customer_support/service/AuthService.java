package com.support.smart_customer_support.service;

import com.support.smart_customer_support.dto.AuthRequest;
import com.support.smart_customer_support.dto.AuthResponse;

public interface AuthService {

	AuthResponse login(AuthRequest request);
}
