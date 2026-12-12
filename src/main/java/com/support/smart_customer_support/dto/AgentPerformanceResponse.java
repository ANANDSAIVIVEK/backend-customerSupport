package com.support.smart_customer_support.dto;

public record AgentPerformanceResponse(Long agentId,
        String agentName,
        long resolvedTickets,
        double averageResolutionHours) {

}
