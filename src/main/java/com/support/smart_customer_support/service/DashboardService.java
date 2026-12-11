package com.support.smart_customer_support.service;

import com.support.smart_customer_support.dto.AdminDashboardResponse;
import com.support.smart_customer_support.dto.AgentDashboardResponse;
import com.support.smart_customer_support.dto.CustomerDashboardResponse;

public interface DashboardService {
	AdminDashboardResponse getAdminDashboard();
	AgentDashboardResponse getAgentDashboard();
	CustomerDashboardResponse getCustomerDashboard();
}
