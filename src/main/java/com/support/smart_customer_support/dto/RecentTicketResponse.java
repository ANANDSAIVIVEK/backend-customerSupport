package com.support.smart_customer_support.dto;

import java.time.LocalDateTime;

import com.support.smart_customer_support.entity.Ticket;

// This DTO represents a ticket displayed in the recent tickets section.
public record RecentTicketResponse(
		Long id,
		String ticketNo,
		String subject,
		Ticket.Status status,
		Ticket.Priority priority,
		LocalDateTime createdAt
		) {

}
