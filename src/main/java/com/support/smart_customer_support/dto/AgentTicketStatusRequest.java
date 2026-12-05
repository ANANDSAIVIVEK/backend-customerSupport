package com.support.smart_customer_support.dto;

import com.support.smart_customer_support.entity.Ticket;

public class AgentTicketStatusRequest {

	 private Ticket.Status status;

	 public Ticket.Status getStatus() {
		 return status;
	 }

	 public void setStatus(Ticket.Status status) {
		 this.status = status;
	 }
	 
}
