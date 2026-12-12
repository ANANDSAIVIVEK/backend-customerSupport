package com.support.smart_customer_support.dto;

public record MonthlyTicketStatusResponse(int year, int month, long ticketCreated, long ticketResolved,
		long unresolvedTickets) {

}
