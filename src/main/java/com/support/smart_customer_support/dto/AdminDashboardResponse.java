package com.support.smart_customer_support.dto;

import java.util.List;
import java.util.Map;

public record AdminDashboardResponse(
		long totalCustomers, long activeCustomers,

		long totalAgents, long activeAgents,

		long totalTickets,

		Map<String, Long> ticketsByStatus,
		Map<String, Long> ticketsByPriority,

		List<AgentWorkloadResponse> agentWorkload,

		List<RecentTicketResponse> recentTicket
		) {

}
