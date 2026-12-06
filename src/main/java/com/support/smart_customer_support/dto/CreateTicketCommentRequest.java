package com.support.smart_customer_support.dto;

public class CreateTicketCommentRequest {

	private Long  ticketId;
	private String comment;
	private Boolean internal = false;
	public CreateTicketCommentRequest(Long ticketId, String comment, Boolean internal) {
		super();
		this.ticketId = ticketId;
		this.comment = comment;
		this.internal = internal;
	}
	public Long getTicketId() {
		return ticketId;
	}
	public void setTicketId(Long ticketId) {
		this.ticketId = ticketId;
	}
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}
	public Boolean getInternal() {
		return internal;
	}
	public void setInternal(Boolean internal) {
		this.internal = internal;
	}
	
	
}
