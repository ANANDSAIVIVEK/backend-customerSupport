package com.support.smart_customer_support.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.entity.TicketComments;
import com.support.smart_customer_support.service.TicketCommentsService;

@RestController
@RequestMapping("/api/comments")
public class TicketCommentsController {
	private final TicketCommentsService commentsService;

	public TicketCommentsController(TicketCommentsService commentsService) {
		this.commentsService = commentsService;
	}

	// 1. Create comment
	@PostMapping
	public TicketComments createComment(@RequestBody TicketComments comment) {
		return commentsService.createComment(comment);
	}

	// 2. Get comments by ticket ID
	@GetMapping("/ticket/{ticketId}")
	public List<TicketComments> getCommentsByTicket(@PathVariable Long ticketId) {
		return commentsService.getCommentsByTicket(ticketId);
	}

	// 3. Get comment by ID
	@GetMapping("/{id}")
	public TicketComments getCommentById(@PathVariable Long id) {
		return commentsService.getCommentById(id);
	}

	// 4. Update comment
	@PutMapping("/{id}")
	public TicketComments updateComment(@PathVariable Long id, @RequestBody TicketComments comment) {
		return commentsService.updateComment(id, comment);
	}

	// 5. Delete comment
	@DeleteMapping("/{id}")
	public String deleteComment(@PathVariable Long id) {
		commentsService.deleteComment(id);
		return "Comment deleted successfully: " + id;
	}
}
