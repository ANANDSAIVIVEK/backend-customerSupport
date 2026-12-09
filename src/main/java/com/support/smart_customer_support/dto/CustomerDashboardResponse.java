package com.support.smart_customer_support.dto;

import java.util.List;
import java.util.Map;

public record CustomerDashboardResponse(
		long totalTickets,

        Map<String, Long> ticketsByStatus,
        Map<String, Long> ticketsByPriority,

        List<RecentTicketResponse> recentTickets) {

}
