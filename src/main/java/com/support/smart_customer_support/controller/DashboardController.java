package com.support.smart_customer_support.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.dto.AdminDashboardResponse;
import com.support.smart_customer_support.dto.AgentDashboardResponse;
import com.support.smart_customer_support.dto.AgentPerformanceResponse;
import com.support.smart_customer_support.dto.AverageResolutionTimeResponse;
import com.support.smart_customer_support.dto.CustomerDashboardResponse;
import com.support.smart_customer_support.dto.MonthlyTicketStatusResponse;
import com.support.smart_customer_support.dto.TicketTrendResponse;
import com.support.smart_customer_support.service.DashboardService;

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

	@GetMapping("/admin/trends")
	@PreAuthorize("hasRole('ADMIN')")
	public List<TicketTrendResponse> getTicketTrends(){
		return dashboardService.getTicketTrends();
	}
	
	@GetMapping("/admin/monthly-stats")
	@PreAuthorize("hasRole('ADMIN')")
public List<MonthlyTicketStatusResponse> getMonthlyStatistics(){
		return dashboardService.getMonthlyStatistics();
	}
	@GetMapping("/admin/agent-performance")
	@PreAuthorize("hasRole('ADMIN')")
	public List<AgentPerformanceResponse> getAgentPerformance() {
	    return dashboardService.getAgentPerformance();
	}

	@GetMapping("/admin/resolution-time")
	@PreAuthorize("hasRole('ADMIN')")
	public AverageResolutionTimeResponse getAverageResolutionTime() {
	    return dashboardService.getAverageResolutionTime();
	}
}
