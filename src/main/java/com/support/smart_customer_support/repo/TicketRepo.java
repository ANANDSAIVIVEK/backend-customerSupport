package com.support.smart_customer_support.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.support.smart_customer_support.entity.Ticket;

@Repository
public interface TicketRepo extends JpaRepository<Ticket, Long> {
	List<Ticket> findByCustomer_Id(Long customerId);

	// Count tickets by status
	long countByStatus(Ticket.Status status);

	// Count tickets by priority
	long countByPriority(Ticket.Priority priority);

	// Customer dashboard
	long countByCustomer_Id(Long customerId);

	long countByCustomer_IdAndStatus(Long customerId, Ticket.Status status);

	long countByCustomer_IdAndPriority(Long customerId, Ticket.Priority priority);

	// Customer's five most recent tickets
	List<Ticket> findTop5ByCustomer_IdOrderByCreatedAtDesc(Long customerId);

	// Admin dashboard: five most recent tickets
	List<Ticket> findTop5ByOrderByCreatedAtDesc();

	// Tickets created within a date range
	List<Ticket> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime start, LocalDateTime end);

	// Tickets resolved within a date range
	List<Ticket> findByResolvedAtGreaterThanEqualAndResolvedAtLessThan(LocalDateTime start, LocalDateTime end);

	// Tickets resolved by a particular agent
	List<Ticket> findByResolvedBy_IdAndResolvedAtIsNotNull(Long agentId);

	// All tickets with a recorded resolver and resolution time
	List<Ticket> findByResolvedByIsNotNullAndResolvedAtIsNotNull();
	
	//overall average resolution calculation
	List<Ticket> findByResolvedAtIsNotNull();
}
