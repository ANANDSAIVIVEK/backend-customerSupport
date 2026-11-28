package com.support.smart_customer_support.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.support.smart_customer_support.entity.Ticket;

@Repository
public interface TicketRepo extends JpaRepository<Ticket,Long>{
	List<Ticket> findByCustomer_Id(Long customerId);
}
