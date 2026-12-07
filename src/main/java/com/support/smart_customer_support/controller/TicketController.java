package com.support.smart_customer_support.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import com.support.smart_customer_support.dto.AgentTicketStatusRequest;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.service.TicketService;

@RestController
@RequestMapping("api/tickets")
public class TicketController {

	private final TicketService ticketService;

	public TicketController(TicketService ticketService) {
		super();
		this.ticketService = ticketService;
	}

	// 1. Submit a new complaint/ticket
	@PostMapping
	public Ticket createTickets(@RequestBody Ticket ticket) {
		return ticketService.createTicket(ticket);
	}

	// 2. View all tickets
	@GetMapping
	public List<Ticket> getAllTickets() {
		return ticketService.getAllTickets();
	}

	// 3. View ticket by ID
	@GetMapping("/{id}")
	public Ticket getTicketById(@PathVariable Long id) {
		return ticketService.getTicketById(id);
	}

	// 4. View customer tickets
	@GetMapping("/customer/{customerId}")
	public List<Ticket> getCustomerTickets(@PathVariable Long customerId) {
		return ticketService.getCustomerTickets(customerId);
	}

	// 5. Update ticket
	@PutMapping("/{id}")
	public Ticket updateTicket(@PathVariable Long id, @RequestBody Ticket ticket) {
		return ticketService.updateTicket(id, ticket);
	}

	// 6. Delete ticket
	@DeleteMapping("/{id}")
	public String deleteTicket(@PathVariable Long id) {
		ticketService.deleteTicket(id);
		return "Ticket Deleted: " + id;
	}

	@PutMapping("/{id}/agent-status")
	public ResponseEntity<Ticket> updateAgentTicketStatus(@PathVariable Long id,
			@RequestBody AgentTicketStatusRequest request) {
		Ticket updatedTicket = ticketService.updateAgentTicketStatus(id, request.getStatus());
		return ResponseEntity.ok(updatedTicket);
	}
}
