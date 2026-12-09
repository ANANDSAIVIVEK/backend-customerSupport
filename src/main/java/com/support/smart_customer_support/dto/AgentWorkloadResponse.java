package com.support.smart_customer_support.dto;

// This represents each agent's current active workload in the admin dashboard.
public record AgentWorkloadResponse(
		Long agentId,
		String agentName,
		long activeAssignedTickets
		) {

}
