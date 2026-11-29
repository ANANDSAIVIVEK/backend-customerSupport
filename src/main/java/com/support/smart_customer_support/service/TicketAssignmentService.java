package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.entity.TicketAssignment;

public interface TicketAssignmentService {
	 TicketAssignment assignTicket(TicketAssignment assignment);

	    List<TicketAssignment> getAllAssignments();

	    TicketAssignment getAssignmentById(Long id);

	    List<TicketAssignment> getAssignmentsByAgent(Long agentId);

	    List<TicketAssignment> getAssignmentsByTicket(Long ticketId);

	    TicketAssignment updateAssignment(Long id, TicketAssignment assignment);

	    void deleteAssignment(Long id);
}
