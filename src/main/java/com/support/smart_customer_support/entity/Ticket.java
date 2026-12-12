package com.support.smart_customer_support.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tickets")
public class Ticket {
	public String getTicketNo() {
		return ticketNo;
	}

	public Sentiment getSentiment() {
		return sentiment;
	}

	public void setSentiment(Sentiment sentiment) {
		this.sentiment = sentiment;
	}

	public BigDecimal getSentimentScore() {
		return sentimentScore;
	}

	public void setSentimentScore(BigDecimal sentimentScore) {
		this.sentimentScore = sentimentScore;
	}

	public String getAiPriorityReason() {
		return aiPriorityReason;
	}

	public void setAiPriorityReason(String aiPriorityReason) {
		this.aiPriorityReason = aiPriorityReason;
	}

	public String getAiSuggestedResolution() {
		return aiSuggestedResolution;
	}

	public void setAiSuggestedResolution(String aiSuggestedResolution) {
		this.aiSuggestedResolution = aiSuggestedResolution;
	}

	public String getResolutionNotes() {
		return resolutionNotes;
	}

	public void setResolutionNotes(String resolutionNotes) {
		this.resolutionNotes = resolutionNotes;
	}

	public Integer getFeedbackRating() {
		return feedbackRating;
	}

	public void setFeedbackRating(Integer feedbackRating) {
		this.feedbackRating = feedbackRating;
	}

	public String getFeedbackComment() {
		return feedbackComment;
	}

	public void setFeedbackComment(String feedbackComment) {
		this.feedbackComment = feedbackComment;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public LocalDateTime getResolvedAt() {
		return resolvedAt;
	}

	public void setResolvedAt(LocalDateTime resolvedAt) {
		this.resolvedAt = resolvedAt;
	}

	public void setTicketNo(String ticketNo) {
		this.ticketNo = ticketNo;
	}

	public Long getId() {
		return id;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public Priority getPriority() {
		return priority;
	}

	public void setPriority(Priority priority) {
		this.priority = priority;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getCustomer() {
		return customer;
	}

	public void setCustomer(User customer) {
		this.customer = customer;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "ticket_no", nullable = false, length = 20)
	private String ticketNo;

	// Relationship with User (customer)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private User customer;

	// Relationship with Category (can be null)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	private Category category;

	@Column(name = "subject", nullable = false, length = 200)
	private String subject;

	@Column(name = "description", nullable = false, columnDefinition = "TEXT")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private Status status = Status.OPEN;

	@Enumerated(EnumType.STRING)
	@Column(name = "priority", nullable = false)
	private Priority priority = Priority.MEDIUM;

	// ========== AI Generated Fields ==========
	@Enumerated(EnumType.STRING)
	@Column(name = "sentiment")
	private Sentiment sentiment;

	@Column(name = "sentiment_score", precision = 3, scale = 2)
	private BigDecimal sentimentScore;

	@Column(name = "ai_priority_reason", columnDefinition = "TEXT")
	private String aiPriorityReason;

	@Column(name = "ai_suggested_resolution", columnDefinition = "TEXT")
	private String aiSuggestedResolution;

	// ========== Resolution & Feedback ==========
	@Column(name = "resolution_notes", columnDefinition = "TEXT")
	private String resolutionNotes;

	@Column(name = "feedback_rating")
	private Integer feedbackRating; // 1 to 5

	@Column(name = "feedback_comment", columnDefinition = "TEXT")
	private String feedbackComment;

	public User getResolvedBy() {
		return resolvedBy;
	}

	public void setResolvedBy(User resolvedBy) {
		this.resolvedBy = resolvedBy;
	}

	// ========== Timestamps ==========
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@Column(name = "resolved_at")
	private LocalDateTime resolvedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resolved_by")
	private User resolvedBy;

	// ========== Enums ==========
	public enum Status {
		OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED
	}

	public enum Priority {
		LOW, MEDIUM, HIGH, CRITICAL
	}

	public enum Sentiment {
		POSITIVE, NEUTRAL, NEGATIVE, ANGRY
	}
}
