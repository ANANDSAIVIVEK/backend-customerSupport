package com.support.smart_customer_support.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.TicketAssignment;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.repo.TicketAssignmentRepo;
import com.support.smart_customer_support.repo.TicketRepo;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.TicketAssignmentService;
@Service
public class TicketAssignmentServiceImpl implements TicketAssignmentService {
	private final TicketAssignmentRepo assignmentRepo;
	private final TicketRepo ticketRepo;
	private final UserRepo userRepo;

	public TicketAssignmentServiceImpl(TicketAssignmentRepo assignmentRepo, TicketRepo ticketRepo, UserRepo userRepo) {

		this.assignmentRepo = assignmentRepo;
		this.ticketRepo = ticketRepo;
		this.userRepo = userRepo;
	}

	@Override
	public TicketAssignment assignTicket(TicketAssignment assignment) {
		Ticket ticket = ticketRepo.findById(assignment.getTicket().getId())
				.orElseThrow(() -> new RuntimeException("Ticket not found"));

		User agent = userRepo.findById(assignment.getAgent().getId())
				.orElseThrow(() -> new RuntimeException("Agent not found"));

		if (agent.getRole() != User.Role.AGENT) {
			throw new RuntimeException("Selected user is not an agent");
		}
		User admin = userRepo.findById(assignment.getAssignedBy().getId())
				.orElseThrow(() -> new RuntimeException("Admin not found"));

		if (admin.getRole() != User.Role.ADMIN) {
			throw new RuntimeException("Only admins can assign tickets");
		}

		assignment.setTicket(ticket);
		assignment.setAgent(agent);
		assignment.setAssignedBy(admin);

		return assignmentRepo.save(assignment);
	}

	@Override
	public List<TicketAssignment> getAllAssignments() {
		return assignmentRepo.findAll();
	}

	@Override
	public TicketAssignment getAssignmentById(Long id) {
		// TODO Auto-generated method stub
		return assignmentRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Assignment not found with ID: " + id));
	}

	@Override
	public List<TicketAssignment> getAssignmentsByAgent(Long agentId) {
		return assignmentRepo.findByAgent_Id(agentId);
	}

	@Override
	public List<TicketAssignment> getAssignmentsByTicket(Long ticketId) {
		return assignmentRepo.findByTicket_Id(ticketId);
	}

	@Override
	public TicketAssignment updateAssignment(Long id, TicketAssignment assignment) {

		TicketAssignment existingAssignment = assignmentRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Assignment not found with ID: " + id));

		User agent = userRepo.findById(assignment.getAgent().getId())
				.orElseThrow(() -> new RuntimeException("Agent not found"));

		if (agent.getRole() != User.Role.AGENT) {
			throw new RuntimeException("Selected user is not an agent");
		}

		existingAssignment.setAgent(agent);
		existingAssignment.setActive(assignment.getActive());

		return assignmentRepo.save(existingAssignment);
	}

	@Override
	public void deleteAssignment(Long id) {

		TicketAssignment assignment = assignmentRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Assignment not found with ID: " + id));

		assignmentRepo.delete(assignment);
	}
}
