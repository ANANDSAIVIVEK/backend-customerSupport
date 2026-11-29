package com.support.smart_customer_support.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.TicketComments;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.repo.TicketCommentsRepo;
import com.support.smart_customer_support.repo.TicketRepo;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.TicketCommentsService;
@Service
public class TicketCommentsServiceImpl implements TicketCommentsService{

	private final TicketCommentsRepo commentsRepo;
    private final TicketRepo ticketRepo;
    private final UserRepo userRepo;
    
    public TicketCommentsServiceImpl(
            TicketCommentsRepo commentsRepo,
            TicketRepo ticketRepo,
            UserRepo userRepo) {

        this.commentsRepo = commentsRepo;
        this.ticketRepo = ticketRepo;
        this.userRepo = userRepo;
    }
	@Override
	public TicketComments createComment(TicketComments comment) {
		Ticket ticket = ticketRepo.findById(comment.getTicket().getId())
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        User author = userRepo.findById(comment.getAuthor().getId())
                .orElseThrow(() -> new RuntimeException("Author not found"));

        comment.setTicket(ticket);
        comment.setAuthor(author);

        // AI-generated comments should be marked by the AI workflow.
        comment.setAiGenerated(false);

        return commentsRepo.save(comment);
	}

	@Override
	public List<TicketComments> getCommentsByTicket(Long ticketId) {
		ticketRepo.findById(ticketId)
        .orElseThrow(() -> new RuntimeException("Ticket not found"));

return commentsRepo.findByTicket_Id(ticketId);
	}

	@Override
	public TicketComments getCommentById(Long id) {
		return commentsRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Comment not found with ID: " + id));

	}

	@Override
	public TicketComments updateComment(Long id, TicketComments comment) {
		TicketComments existingComment = commentsRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Comment not found with ID: " + id));

        existingComment.setComment(comment.getComment());

        return commentsRepo.save(existingComment);

	}

	@Override
	public void deleteComment(Long id) {
		TicketComments existingComment = commentsRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Comment not found with ID: " + id));

        commentsRepo.delete(existingComment);
		
	}

}
