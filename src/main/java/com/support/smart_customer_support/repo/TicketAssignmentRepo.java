package com.support.smart_customer_support.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.support.smart_customer_support.entity.TicketAssignment;

@Repository
public interface TicketAssignmentRepo extends JpaRepository<TicketAssignment, Long> {
	List<TicketAssignment> findByAgent_Id(Long agentId);

	List<TicketAssignment> findByTicket_Id(Long ticketId);

	// All active assignments
	List<TicketAssignment> findByActiveTrue();

	// Active assignments belonging to an agent
	List<TicketAssignment> findByAgent_IdAndActiveTrue(Long agentId);

	// Agent's five most recent active assignments
	List<TicketAssignment> findTop5ByAgent_IdAndActiveTrueOrderByAssignedAtDesc(Long agentId);
	
	long countByAgent_IdAndActiveTrue(Long agentId);
}
