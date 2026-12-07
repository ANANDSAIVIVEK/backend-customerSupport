package com.support.smart_customer_support.service.impl;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.support.smart_customer_support.dto.AssignTicketRequest;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.TicketAssignment;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.exception.ForbiddenException;
import com.support.smart_customer_support.exception.ResourceNotFoundException;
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

	// Get currently logged-in user using JWT authentication
	private User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new AccessDeniedException("User is not authenticated");
		}

		String email = authentication.getName();

		return userRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	// Only ADMIN can perform assignment management
	private User getCurrentAdmin() {
		User user = getCurrentUser();
		if (user.getRole() != User.Role.ADMIN) {
			throw new AccessDeniedException("Only ADMIN can manage ticket assignments");
		}
		if (!Boolean.TRUE.equals(user.getActive())) {
			throw new AccessDeniedException("Admin account is inactive");
		}
		return user;
	}

	// Validate selected agent
	private User getValidAgent(Long agentId) {
		User agent = userRepo.findById(agentId).orElseThrow(() -> new ResourceNotFoundException("Agent not found"));
		if (agent.getRole() != User.Role.AGENT) {
			throw new ForbiddenException("Selected user is not an agent");
		}
		if (!Boolean.TRUE.equals(agent.getActive())) {
			throw new ForbiddenException("Selected agent is inactive");
		}
		return agent;
	}

	// Check whether ticket already has an active assignment
	private void checkActiveAssignment(Long ticketId, Long excludeId) {
		List<TicketAssignment> assignments = assignmentRepo.findByTicket_Id(ticketId);
		boolean alreadyAssigned = assignments.stream()
				.anyMatch(assignment -> Boolean.TRUE.equals(assignment.getActive())
						&& (excludeId == null || !assignment.getId().equals(excludeId)));
		if (alreadyAssigned) {
			throw new ForbiddenException("Ticket already has an active assignment");
		}
	}

	@Override
	public TicketAssignment assignTicket(AssignTicketRequest request) {

		User admin = getCurrentAdmin();

		Ticket ticket = ticketRepo.findById(request.getTicketId())
				.orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

		User agent = getValidAgent(request.getAgentId());

		checkActiveAssignment(ticket.getId(), null);

		TicketAssignment assignment = new TicketAssignment();

		assignment.setTicket(ticket);
		assignment.setAgent(agent);
		assignment.setAssignedBy(admin);
		assignment.setActive(true);

		ticket.setStatus(Ticket.Status.ASSIGNED);
		ticketRepo.save(ticket);
		return assignmentRepo.save(assignment);
	}

	@Override
	public List<TicketAssignment> getAllAssignments() {
		getCurrentAdmin();
		return assignmentRepo.findAll();
	}

	@Override
	public TicketAssignment getAssignmentById(Long id) {
		getCurrentAdmin();
		return assignmentRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Assignment not found with ID: " + id));
	}

	@Override
	public List<TicketAssignment> getAssignmentsByAgent(Long agentId) {
		getCurrentAdmin();
		return assignmentRepo.findByAgent_Id(agentId);
	}

	@Override
	public List<TicketAssignment> getAssignmentsByTicket(Long ticketId) {
		getCurrentAdmin();
		return assignmentRepo.findByTicket_Id(ticketId);
	}

	@Override
	public TicketAssignment updateAssignment(Long id, AssignTicketRequest request) {

		User admin = getCurrentAdmin();
		TicketAssignment existingAssignment = assignmentRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

		if (!Boolean.TRUE.equals(existingAssignment.getActive())) {
			throw new ForbiddenException("Cannot update an inactive assignment");
		}

		User agent = getValidAgent(request.getAgentId());

		if (agent.getRole() != User.Role.AGENT) {
			throw new ForbiddenException("Selected user is not an agent");
		}

		checkActiveAssignment(existingAssignment.getTicket().getId(), id);

		existingAssignment.setAgent(agent);
		existingAssignment.setAssignedBy(admin);

		return assignmentRepo.save(existingAssignment);
	}

	@Override
	public void deleteAssignment(Long id) {
		getCurrentAdmin();
		TicketAssignment assignment = assignmentRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
		// Keep assignment history instead of permanently deleting it
		assignment.setActive(false);

		assignmentRepo.save(assignment);
	}

	// Agent can see only their own assignments
	@Override
	public List<TicketAssignment> getMyAssignment() {
		User currentUser = getCurrentUser();
		if (currentUser.getRole() != User.Role.AGENT) {
			throw new AccessDeniedException("Only agents can view this endpoint");
		}

		if (!Boolean.TRUE.equals(currentUser.getActive())) {
			throw new AccessDeniedException("Agent account is inactive");
		}

		return assignmentRepo.findByAgent_Id(currentUser.getId()).stream()
				.filter(assignment -> Boolean.TRUE.equals(assignment.getActive())).toList();
	}
}
