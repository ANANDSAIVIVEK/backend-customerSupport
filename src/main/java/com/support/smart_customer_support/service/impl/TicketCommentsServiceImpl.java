package com.support.smart_customer_support.service.impl;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.support.smart_customer_support.dto.CreateTicketCommentRequest;
import com.support.smart_customer_support.dto.TicketCommentResponse;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.TicketComments;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.exception.BadRequestException;
import com.support.smart_customer_support.exception.ForbiddenException;
import com.support.smart_customer_support.exception.ResourceNotFoundException;
import com.support.smart_customer_support.repo.TicketAssignmentRepo;
import com.support.smart_customer_support.repo.TicketCommentsRepo;
import com.support.smart_customer_support.repo.TicketRepo;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.TicketCommentsService;

@Service
@Transactional
public class TicketCommentsServiceImpl implements TicketCommentsService {

	private final TicketCommentsRepo commentsRepo;
	private final TicketRepo ticketRepo;
	private final UserRepo userRepo;
	private final TicketAssignmentRepo assignmentRepo;

	public TicketCommentsServiceImpl(TicketCommentsRepo commentsRepo, TicketRepo ticketRepo, UserRepo userRepo,
			TicketAssignmentRepo assignmentRepo) {

		this.commentsRepo = commentsRepo;
		this.ticketRepo = ticketRepo;
		this.userRepo = userRepo;
		this.assignmentRepo = assignmentRepo;

	}

	// Get currently logged-in user from JWT authentication
	private User getCurrentUser() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()) {
			throw new RuntimeException("User is not authenticated");
		}
		return userRepo.findByEmail(authentication.getName()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	// Check whether the current agent is assigned to this ticket
	private boolean isAssignedAgent(Long ticketId, Long agentId) {

		return assignmentRepo.findByTicket_Id(ticketId).stream()
				.anyMatch(assignment -> Boolean.TRUE.equals(assignment.getActive())
						&& assignment.getAgent().getId().equals(agentId));
	}

	// Check whether the current user can access the ticket
	private void checkTicketAccess(Ticket ticket, User user) {

		if (!Boolean.TRUE.equals(user.getActive())) {
			throw new ForbiddenException("Your account is inactive");
		}

		switch (user.getRole()) {

		case ADMIN:
			return;

		case CUSTOMER:

			if (!ticket.getCustomer().getId().equals(user.getId())) {
				throw new ForbiddenException("You cannot access this ticket");
			}
			return;

		case AGENT:

			if (!isAssignedAgent(ticket.getId(), user.getId())) {
				throw new ForbiddenException("You are not assigned to this ticket");
			}
			return;

		default:
			throw new ForbiddenException("Access denied");
		}
	}

	// Convert entity to response DTO
	private TicketCommentResponse toResponse(TicketComments comment) {

		TicketCommentResponse response = new TicketCommentResponse();

		response.setId(comment.getId());
		response.setTicketId(comment.getTicket().getId());
		response.setAuthorId(comment.getAuthor().getId());
		response.setAuthorName(comment.getAuthor().getName());
		response.setAuthorRole(comment.getAuthor().getRole().name());
		response.setComment(comment.getComment());
		response.setInternal(comment.getInternal());
		response.setAiGenerated(comment.getAiGenerated());
		response.setCreatedAt(comment.getCreatedAt());

		return response;
	}

	@Override
	public void deleteComment(Long id) {
		User currentUser = getCurrentUser();

        TicketComments existingComment = commentsRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        checkTicketAccess(existingComment.getTicket(), currentUser);

        boolean isAdmin = currentUser.getRole() == User.Role.ADMIN;
        boolean isAuthor = existingComment.getAuthor().getId()
                .equals(currentUser.getId());

        if (!isAdmin && !isAuthor) {
            throw new ForbiddenException(
                    "You can only delete your own comments");
        }

        commentsRepo.delete(existingComment);

	}

	@Override
	public TicketCommentResponse createComment(CreateTicketCommentRequest request) {
		User currentUser = getCurrentUser();

		if (request.getTicketId() == null) {
			throw new BadRequestException("Ticket ID is required");
		}

		if (request.getComment() == null || request.getComment().isBlank()) {
			throw new BadRequestException("Comment cannot be empty");
		}

		Ticket ticket = ticketRepo.findById(request.getTicketId())
				.orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

		checkTicketAccess(ticket, currentUser);

		boolean internal = Boolean.TRUE.equals(request.getInternal());

		// Customers cannot create internal notes
		if (internal && currentUser.getRole() == User.Role.CUSTOMER) {
			throw new ForbiddenException("Customers cannot create internal notes");
		}

		TicketComments comment = new TicketComments();

		comment.setTicket(ticket);
		comment.setAuthor(currentUser);
		comment.setComment(request.getComment().trim());
		comment.setInternal(internal);

		// Only the AI workflow should mark a comment as AI-generated
		comment.setAiGenerated(false);

		return toResponse(commentsRepo.save(comment));
	}

	@Override
	public TicketCommentResponse updateComment(Long id, CreateTicketCommentRequest request) {
		User currentUser = getCurrentUser();

		TicketComments existingComment = commentsRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

		checkTicketAccess(existingComment.getTicket(), currentUser);

		// Only the author or an admin can edit a comment
		boolean isAdmin = currentUser.getRole() == User.Role.ADMIN;
		boolean isAuthor = existingComment.getAuthor().getId().equals(currentUser.getId());

		if (!isAdmin && !isAuthor) {
			throw new ForbiddenException("You can only edit your own comments");
		}

		if (request.getComment() == null || request.getComment().isBlank()) {
			throw new BadRequestException("Comment cannot be empty");
		}

		// Do not allow the request to change ticket, author,
		// internal status, or AI-generated status.
		existingComment.setComment(request.getComment().trim());

		return toResponse(commentsRepo.save(existingComment));
	}

	@Override
	@Transactional(readOnly = true)
	public List<TicketCommentResponse> getCommentsByTicket(Long ticketId) {
		User currentUser = getCurrentUser();

		Ticket ticket = ticketRepo.findById(ticketId).orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

		checkTicketAccess(ticket, currentUser);

		return commentsRepo.findByTicket_Id(ticketId).stream().filter(
				comment -> currentUser.getRole() != User.Role.CUSTOMER || !Boolean.TRUE.equals(comment.getInternal()))
				.map(this::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public TicketCommentResponse getCommentById(Long id) {
		User currentUser = getCurrentUser();

		TicketComments comment = commentsRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

		checkTicketAccess(comment.getTicket(), currentUser);

		if (currentUser.getRole() == User.Role.CUSTOMER && Boolean.TRUE.equals(comment.getInternal())) {
			throw new ResourceNotFoundException("Comment not found");
		}

		return toResponse(comment);
	}

}
