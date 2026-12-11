package com.support.smart_customer_support.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.dto.AdminDashboardResponse;
import com.support.smart_customer_support.dto.AgentDashboardResponse;
import com.support.smart_customer_support.dto.CustomerDashboardResponse;
import com.support.smart_customer_support.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
	private final DashboardService dashboardService;

	public DashboardController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	// Admin dashboard
	@GetMapping("/admin")
	@PreAuthorize("hasRole('ADMIN')")
	public AdminDashboardResponse getAdminDashboard() {

		return dashboardService.getAdminDashboard();
	}

	// Agent dashboard
	@GetMapping("/agent")
	@PreAuthorize("hasRole('AGENT')")
	public AgentDashboardResponse getAgentDashboard() {

		return dashboardService.getAgentDashboard();
	}

	// Agent dashboard
	@GetMapping("/customer")
	@PreAuthorize("hasRole('CUSTOMER')")
	public CustomerDashboardResponse getCustomerDashboard() {

		return dashboardService.getCustomerDashboard();
	}

}
