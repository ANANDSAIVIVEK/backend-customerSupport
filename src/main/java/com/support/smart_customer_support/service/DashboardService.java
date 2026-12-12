package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.dto.AdminDashboardResponse;
import com.support.smart_customer_support.dto.AgentDashboardResponse;
import com.support.smart_customer_support.dto.AgentPerformanceResponse;
import com.support.smart_customer_support.dto.AverageResolutionTimeResponse;
import com.support.smart_customer_support.dto.CustomerDashboardResponse;
import com.support.smart_customer_support.dto.MonthlyTicketStatusResponse;
import com.support.smart_customer_support.dto.TicketTrendResponse;

public interface DashboardService {
	AdminDashboardResponse getAdminDashboard();

	AgentDashboardResponse getAgentDashboard();

	CustomerDashboardResponse getCustomerDashboard();

	List<TicketTrendResponse> getTicketTrends();

	List<MonthlyTicketStatusResponse> getMonthlyStatistics();

	List<AgentPerformanceResponse> getAgentPerformance();

	AverageResolutionTimeResponse getAverageResolutionTime();
}
