package com.support.smart_customer_support.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.Category;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.repo.CategoryRepo;
import com.support.smart_customer_support.repo.TicketRepo;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.TicketService;

@Service
public class TicketServiceImpl implements TicketService {

	private final TicketRepo ticketRepo;
	private final UserRepo userRepo;
	private final CategoryRepo categoryRepo;

//create constructor
	public TicketServiceImpl(TicketRepo ticketRepo, UserRepo userRepo, CategoryRepo categoryRepo) {
		super();
		this.ticketRepo = ticketRepo;
		this.userRepo = userRepo;
		this.categoryRepo = categoryRepo;
	}

	
	@Override
	public Ticket createTicket(Ticket ticket) {
		// 1. Get the existing customer
		User customer = userRepo.findById(ticket.getCustomer().getId()).orElseThrow(() -> new RuntimeException("Customer not found"));
		 // 2. Set the customer
		ticket.setCustomer(customer);
		// 3. Get the category if provided
		if(ticket.getCategory()!= null) {
			Category category = categoryRepo.findById(ticket.getCategory().getId()).orElseThrow(() -> new RuntimeException("category not found"));
			ticket.setCategory(category);
		}
		 // 4. Generate a unique ticket number
		ticket.setTicketNo("TCK-"+UUID.randomUUID().toString().substring(0,8).toUpperCase());
		 // 5. Save the ticket
		return ticketRepo.save(ticket);
	}

	@Override
	public List<Ticket> getAllTickets() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Ticket getTicketById(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Ticket getCustomerTickets(Long customerId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Ticket updateTicket(Long id, Ticket ticket) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteTicket(Long id) {
		// TODO Auto-generated method stub

	}

}
