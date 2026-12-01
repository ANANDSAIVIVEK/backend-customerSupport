package com.support.smart_customer_support.dto;

public class RegisterRequest {

	private final String name;
	private final String email;
	private final String password;
	private final String phone;
	
	public String getName() {
		return name;
	}
	public RegisterRequest(String name, String email, String password, String phone) {
		super();
		this.name = name;
		this.email = email;
		this.password = password;
		this.phone = phone;
	}
	public String getEmail() {
		return email;
	}
	public String getPassword() {
		return password;
	}
	public String getPhone() {
		return phone;
	}
	
}
