package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.dto.CreateTicketCommentRequest;
import com.support.smart_customer_support.dto.TicketCommentResponse;
//import com.support.smart_customer_support.entity.TicketComments;

public interface TicketCommentsService {
	TicketCommentResponse createComment(CreateTicketCommentRequest request);

    List<TicketCommentResponse> getCommentsByTicket(Long ticketId);

    TicketCommentResponse getCommentById(Long id);

    TicketCommentResponse updateComment(Long id, CreateTicketCommentRequest request);

    void deleteComment(Long id);
}
