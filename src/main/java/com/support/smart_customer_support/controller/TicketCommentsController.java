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

import com.support.smart_customer_support.dto.CreateTicketCommentRequest;
import com.support.smart_customer_support.dto.TicketCommentResponse;
import com.support.smart_customer_support.entity.TicketComments;
import com.support.smart_customer_support.service.TicketCommentsService;

@RestController
@RequestMapping("/api/comments")
public class TicketCommentsController {
	private final TicketCommentsService commentsService;

	public TicketCommentsController(TicketCommentsService commentsService) {
		this.commentsService = commentsService;
	}

	// 1. Create comment or internal note
	@PostMapping
	public ResponseEntity<TicketCommentResponse> createComment(@RequestBody CreateTicketCommentRequest request) {

		return ResponseEntity.ok(commentsService.createComment(request));
	}

	// 2. Get comments for a ticket
	@GetMapping("/ticket/{ticketId}")
	public ResponseEntity<List<TicketCommentResponse>> getCommentsByTicket(@PathVariable Long ticketId) {

		return ResponseEntity.ok(commentsService.getCommentsByTicket(ticketId));
	}
	

	// Get one comment
	@GetMapping("/{id}")
	public ResponseEntity<TicketCommentResponse> getCommentById(@PathVariable Long id) {

		return ResponseEntity.ok(commentsService.getCommentById(id));
	}

	// Edit a comment
	@PutMapping("/{id}")
	public ResponseEntity<TicketCommentResponse> updateComment(@PathVariable Long id,
			@RequestBody CreateTicketCommentRequest request) {

		return ResponseEntity.ok(commentsService.updateComment(id, request));
	}

	// 5. Delete comment
	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteComment(@PathVariable Long id) {
		commentsService.deleteComment(id);
		return ResponseEntity.ok("Comment deleted successfully" );
	}
}
