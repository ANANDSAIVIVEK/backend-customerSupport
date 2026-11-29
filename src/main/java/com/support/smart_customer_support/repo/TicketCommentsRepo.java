package com.support.smart_customer_support.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.support.smart_customer_support.entity.TicketComments;

@Repository
public interface TicketCommentsRepo extends JpaRepository<TicketComments, Long> {

	List<TicketComments> findByTicket_Id(Long ticketId);

}
