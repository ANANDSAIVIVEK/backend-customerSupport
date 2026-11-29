package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.entity.TicketComments;

public interface TicketCommentsService {
	TicketComments createComment(TicketComments comment);

    List<TicketComments> getCommentsByTicket(Long ticketId);

    TicketComments getCommentById(Long id);

    TicketComments updateComment(Long id, TicketComments comment);

    void deleteComment(Long id);
}
