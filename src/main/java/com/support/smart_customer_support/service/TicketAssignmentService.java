package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.dto.AssignTicketRequest;
import com.support.smart_customer_support.entity.TicketAssignment;

public interface TicketAssignmentService {
	 	TicketAssignment assignTicket(AssignTicketRequest request);

	    List<TicketAssignment> getAllAssignments();

	    TicketAssignment getAssignmentById(Long id);

	    List<TicketAssignment> getAssignmentsByAgent(Long agentId);

	    List<TicketAssignment> getAssignmentsByTicket(Long ticketId);

	    TicketAssignment updateAssignment(Long id, AssignTicketRequest request);

	    void deleteAssignment(Long id);
	    
	    List<TicketAssignment> getMyAssignment();
}
