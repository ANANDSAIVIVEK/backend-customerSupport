package com.support.smart_customer_support.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.Category;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.Ticket.Status;
import com.support.smart_customer_support.entity.TicketAssignment;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.exception.BadRequestException;
import com.support.smart_customer_support.exception.ForbiddenException;
import com.support.smart_customer_support.exception.ResourceNotFoundException;
import com.support.smart_customer_support.repo.CategoryRepo;
import com.support.smart_customer_support.repo.TicketAssignmentRepo;
import com.support.smart_customer_support.repo.TicketRepo;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.TicketService;

@Service
public class TicketServiceImpl implements TicketService {

	private final TicketRepo ticketRepo;
	private final UserRepo userRepo;
	private final CategoryRepo categoryRepo;
	private final TicketAssignmentRepo assignmentRepo;

	// create constructor
	public TicketServiceImpl(TicketRepo ticketRepo, UserRepo userRepo, CategoryRepo categoryRepo,
			TicketAssignmentRepo assignmentRepo) {
		super();
		this.ticketRepo = ticketRepo;
		this.userRepo = userRepo;
		this.categoryRepo = categoryRepo;
		this.assignmentRepo = assignmentRepo;
	}

	// Get currently logged-in user
	private User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new AccessDeniedException("User is not authenticated");
		}
		String email = authentication.getName();
		return userRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	// Check whether current user is ADMIN
	private boolean isAdmin(User user) {
		return user.getRole() == User.Role.ADMIN;
	}

	// Check whether current user is AGENT
	private boolean isAgent(User user) {
		return user.getRole() == User.Role.AGENT;
	}

	// Check whether agent is assigned to a ticket
	private boolean isAssignedAgent(Long ticketId, Long agentId) {

		List<TicketAssignment> assignments = assignmentRepo.findByTicket_Id(ticketId);

		return assignments.stream().anyMatch(assignment -> assignment.getAgent().getId().equals(agentId)
				&& Boolean.TRUE.equals(assignment.getActive()));
	}

	// Find ticket
	private Ticket findTicket(Long id) {

		return ticketRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));
	}

	// 1. Create ticket
	@Override
	public Ticket createTicket(Ticket ticket) {
		User currentUser = getCurrentUser();
		User customer;
		if (currentUser.getRole() == User.Role.CUSTOMER) {
			// Customers can create tickets only for themselves
			customer = currentUser;
		} else if (isAdmin(currentUser)) {
			// Admin can create a ticket for a selected customer
			if (ticket.getCustomer() == null || ticket.getCustomer().getId() == null) {
				throw new BadRequestException("Customer ID is required");
			}
			customer = userRepo.findById(ticket.getCustomer().getId())
					.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

			if (customer.getRole() != User.Role.CUSTOMER) {
				throw new ForbiddenException("Ticket must belong to a customer");
			}
		} else {
			throw new AccessDeniedException("Agents cannot create customer tickets");
		}
		ticket.setCustomer(customer);
		if (ticket.getCategory() != null && ticket.getCategory().getId() != null) {

			Category category = categoryRepo.findById(ticket.getCategory().getId())
					.orElseThrow(() -> new ResourceNotFoundException("Category not found"));

			ticket.setCategory(category);
		} else {
			ticket.setCategory(null);
		}

		ticket.setTicketNo("TCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

		return ticketRepo.save(ticket);

	}

	// 2. View all tickets - ADMIN only
	@Override
	public List<Ticket> getAllTickets() {
		User currentUser = getCurrentUser();
		if (!isAdmin(currentUser)) {
			throw new AccessDeniedException("Only administrators can view all tickets");
		}
		return ticketRepo.findAll();
	}

	// 3. View ticket by ID
	@Override
	public Ticket getTicketById(Long id) {
		User currentUser = getCurrentUser();
		Ticket ticket = findTicket(id);
		if (isAdmin(currentUser)) {
			return ticket;
		}
		if (currentUser.getRole() == User.Role.CUSTOMER && ticket.getCustomer().getId().equals(currentUser.getId())) {
			return ticket;
		}
		if (isAgent(currentUser) && isAssignedAgent(id, currentUser.getId())) {
			return ticket;
		}
		throw new AccessDeniedException("You are not allowed to view this ticket");
	}

	// 4. View customer tickets
	@Override
	public List<Ticket> getCustomerTickets(Long customerId) {
		User currentUser = getCurrentUser();
		if (isAdmin(currentUser)) {
			return ticketRepo.findByCustomer_Id(customerId);
		}
		if (currentUser.getRole() == User.Role.CUSTOMER && currentUser.getId().equals(customerId)) {
			return ticketRepo.findByCustomer_Id(currentUser.getId());
		}
		throw new AccessDeniedException("You cannot view these customer tickets");
	}

	// update Tickets
	@Override
	public Ticket updateTicket(Long id, Ticket ticket) {
		User currentUser = getCurrentUser();
		Ticket existingTicket = findTicket(id);
		if (isAdmin(currentUser)) {
			// Admin can update all permitted ticket fields
			existingTicket.setSubject(ticket.getSubject());
			existingTicket.setDescription(ticket.getDescription());
			Ticket.Status previousStatus = existingTicket.getStatus();
			existingTicket.setStatus(ticket.getStatus());
			if(ticket.getStatus() == Ticket.Status.RESOLVED && previousStatus != Ticket.Status.RESOLVED){
				existingTicket.setResolvedAt(LocalDateTime.now());
				existingTicket.setResolvedBy(currentUser);
			}
			existingTicket.setPriority(ticket.getPriority());
		} else if (isAgent(currentUser) && isAssignedAgent(id, currentUser.getId())) {
			// Agent can update ticket status only
			existingTicket.setStatus(ticket.getStatus());
		} else {
			throw new AccessDeniedException("You are not allowed to update this ticket");
		}
		return ticketRepo.save(existingTicket);
	}

	@Override
	public void deleteTicket(Long id) {
		User currentUser = getCurrentUser();
		if (!isAdmin(currentUser)) {
			throw new AccessDeniedException("Only administrators can delete tickets");
		}
		Ticket ticket = findTicket(id);
		ticketRepo.delete(ticket);

	}

	@Override
	public Ticket updateAgentTicketStatus(Long ticketId, Status status) {
		User currentUser = getCurrentUser();
		if (currentUser.getRole() != User.Role.AGENT) {
			throw new AccessDeniedException("Only agents can update ticket status");
		}
		if (!Boolean.TRUE.equals(currentUser.getActive())) {
			throw new AccessDeniedException("Agent account is inactive");
		}
		Ticket ticket = findTicket(ticketId);
		// Verify that this ticket is assigned to the logged-in agent
		if (!isAssignedAgent(ticketId, currentUser.getId())) {
			throw new AccessDeniedException("You are not assigned to this ticket");
		}

		// Allow only these status transitions
		if (ticket.getStatus() != Ticket.Status.ASSIGNED && ticket.getStatus() != Ticket.Status.IN_PROGRESS) {
			throw new BadRequestException("This ticket cannot be updated from its current status");
		}
		if (status != Ticket.Status.IN_PROGRESS && status != Ticket.Status.RESOLVED) {
			throw new BadRequestException("Agents can only set IN_PROGRESS or RESOLVED status");
		}
		// Prevent skipping directly from ASSIGNED to RESOLVED
		if (ticket.getStatus() == Ticket.Status.ASSIGNED && status == Ticket.Status.RESOLVED) {
			throw new BadRequestException("Move the ticket to IN_PROGRESS before resolving it");
		}
		ticket.setStatus(status);
		if (status == Ticket.Status.RESOLVED) {
			ticket.setResolvedAt(LocalDateTime.now());
			ticket.setResolvedBy(currentUser);
		}

		return ticketRepo.save(ticket);
	}

}
