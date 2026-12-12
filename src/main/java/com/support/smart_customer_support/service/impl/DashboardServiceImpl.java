package com.support.smart_customer_support.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.support.smart_customer_support.dto.AdminDashboardResponse;
import com.support.smart_customer_support.dto.AgentDashboardResponse;
import com.support.smart_customer_support.dto.AgentPerformanceResponse;
import com.support.smart_customer_support.dto.AgentWorkloadResponse;
import com.support.smart_customer_support.dto.AverageResolutionTimeResponse;
import com.support.smart_customer_support.dto.CustomerDashboardResponse;
import com.support.smart_customer_support.dto.MonthlyTicketStatusResponse;
import com.support.smart_customer_support.dto.RecentTicketResponse;
import com.support.smart_customer_support.dto.TicketTrendResponse;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.entity.TicketAssignment;
import com.support.smart_customer_support.entity.User;
import com.support.smart_customer_support.repo.TicketAssignmentRepo;
import com.support.smart_customer_support.repo.TicketRepo;
import com.support.smart_customer_support.repo.UserRepo;
import com.support.smart_customer_support.service.DashboardService;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

	private final UserRepo userRepo;
	private final TicketRepo ticketRepo;
	private final TicketAssignmentRepo assignmentRepo;

	public DashboardServiceImpl(UserRepo userRepo, TicketRepo ticketRepo, TicketAssignmentRepo assignmentRepo) {
		super();
		this.userRepo = userRepo;
		this.ticketRepo = ticketRepo;
		this.assignmentRepo = assignmentRepo;
	}

	// Get the currently authenticated user using their JWT email
	private User getLoggedInUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String email = authentication.getName();
		return userRepo.findByEmail(email).orElseThrow(() -> new IllegalStateException("Loggin in user not found"));
	}

	// Convert a Ticket entity into a dashboard DTO
	private RecentTicketResponse toRecentTicket(Ticket ticket) {
		return new RecentTicketResponse(ticket.getId(), ticket.getTicketNo(), ticket.getSubject(), ticket.getStatus(),
				ticket.getPriority(), ticket.getCreatedAt());
	}

	// Build status counts for all ticket statuses
	private Map<String, Long> getStatusCounts() {

		Map<String, Long> counts = new LinkedHashMap<>();

		for (Ticket.Status status : Ticket.Status.values()) {
			counts.put(status.name(), ticketRepo.countByStatus(status));
		}

		return counts;
	}

	// Build priority counts for all ticket priorities
	private Map<String, Long> getPriorityCounts() {

		Map<String, Long> counts = new LinkedHashMap<>();

		for (Ticket.Priority priority : Ticket.Priority.values()) {
			counts.put(priority.name(), ticketRepo.countByPriority(priority));
		}

		return counts;
	}

	// Admin dashboard
	@Override
	public AdminDashboardResponse getAdminDashboard() {
		long totalCustomers = userRepo.countByRole(User.Role.CUSTOMER);
		long activeCustomers = userRepo.countByRoleAndActiveTrue(User.Role.CUSTOMER);
		long totalAgents = userRepo.countByRole(User.Role.AGENT);
		long activeAgents = userRepo.countByRoleAndActiveTrue(User.Role.AGENT);
		long totalTickets = ticketRepo.count();
		// Agent workload
		List<User> agents = userRepo.findByRoleAndActiveTrue(User.Role.AGENT);
		List<AgentWorkloadResponse> workload = new ArrayList<>();

		for (User agent : agents) {

			long activeAssignments = assignmentRepo.countByAgent_IdAndActiveTrue(agent.getId());

			workload.add(new AgentWorkloadResponse(agent.getId(), agent.getName(), activeAssignments));
		}

		// Recent tickets
		List<RecentTicketResponse> recentTickets = ticketRepo.findTop5ByOrderByCreatedAtDesc().stream()
				.map(this::toRecentTicket).toList();
		return new AdminDashboardResponse(totalCustomers, activeCustomers, totalAgents, activeAgents, totalTickets,
				getStatusCounts(), getPriorityCounts(), workload, recentTickets);
	}

	// Agent dashboard
	@Override
	public AgentDashboardResponse getAgentDashboard() {
		User agent = getLoggedInUser();
		List<TicketAssignment> assignments = assignmentRepo.findByAgent_IdAndActiveTrue(agent.getId());
		Map<String, Long> statusCounts = new LinkedHashMap<>();
		Map<String, Long> priorityCounts = new LinkedHashMap<>();
		// Initialize all statuses and priorities to zero
		for (Ticket.Status status : Ticket.Status.values()) {
			statusCounts.put(status.name(), 0L);
		}
		for (Ticket.Priority priority : Ticket.Priority.values()) {
			priorityCounts.put(priority.name(), 0L);
		}

		// Count only tickets with active assignments
		for (TicketAssignment assignment : assignments) {

			Ticket ticket = assignment.getTicket();

			statusCounts.merge(ticket.getStatus().name(), 1L, Long::sum);

			priorityCounts.merge(ticket.getPriority().name(), 1L, Long::sum);
		}

		// Five most recent active assignments
		List<RecentTicketResponse> recentTickets = assignmentRepo
				.findTop5ByAgent_IdAndActiveTrueOrderByAssignedAtDesc(agent.getId()).stream()
				.map(TicketAssignment::getTicket).map(this::toRecentTicket).toList();

		return new AgentDashboardResponse(assignments.size(), statusCounts, priorityCounts, recentTickets);
	}

	@Override
	public CustomerDashboardResponse getCustomerDashboard() {
		User customer = getLoggedInUser();

		Long customerId = customer.getId();

		long totalTickets = ticketRepo.countByCustomer_Id(customerId);

		Map<String, Long> statusCounts = new LinkedHashMap<>();
		Map<String, Long> priorityCounts = new LinkedHashMap<>();

		// Count this customer's tickets by status
		for (Ticket.Status status : Ticket.Status.values()) {

			statusCounts.put(status.name(), ticketRepo.countByCustomer_IdAndStatus(customerId, status));
		}

		// Count this customer's tickets by priority
		for (Ticket.Priority priority : Ticket.Priority.values()) {

			priorityCounts.put(priority.name(), ticketRepo.countByCustomer_IdAndPriority(customerId, priority));
		}

		// Five most recent tickets belonging to this customer
		List<RecentTicketResponse> recentTickets = ticketRepo.findTop5ByCustomer_IdOrderByCreatedAtDesc(customerId)
				.stream().map(this::toRecentTicket).toList();

		return new CustomerDashboardResponse(totalTickets, statusCounts, priorityCounts, recentTickets);
	}

	private double calculateAverageResolutionHours(List<Ticket> tickets) {
		double totalHours = 0.0;
		long validTickets = 0;

		for (Ticket ticket : tickets) {
			LocalDateTime createdAt = ticket.getCreatedAt();
			LocalDateTime resolvedAt = ticket.getResolvedAt();
			if (createdAt == null || resolvedAt == null)
				continue;
			long seconds = ChronoUnit.SECONDS.between(createdAt, resolvedAt);
			// Ignore invalid negative durations
			if (seconds < 0)
				continue;
			totalHours += seconds / 3600.0;
			validTickets++;
		}
		if (validTickets == 0)
			return 0.0;

		return Math.round((totalHours / validTickets) * 100.0) / 100.0; // to give exact hours 2.46 -> may give 2 hours
																		// by multiplying 100, 246 -> 2.46 hours

	}

	@Override
	public List<TicketTrendResponse> getTicketTrends() {
		LocalDate today = LocalDate.now();
		LocalDate startDate = today.minusDays(29);
		LocalDateTime start = startDate.atStartOfDay();
		LocalDateTime end = today.plusDays(1).atStartOfDay();
		List<Ticket> createdTickets = ticketRepo.findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(start, end);
		List<Ticket> resolvedTickets = ticketRepo.findByResolvedAtGreaterThanEqualAndResolvedAtLessThan(start, end);
		Map<LocalDate, Long> createdCounts = createdTickets.stream().filter(t -> t.getCreatedAt() != null)
				.collect(Collectors.groupingBy(t -> t.getCreatedAt().toLocalDate(), Collectors.counting()));

		Map<LocalDate, Long> resolvedCounts = resolvedTickets.stream().filter(t -> t.getResolvedAt() != null)
				.collect(Collectors.groupingBy(t -> t.getResolvedAt().toLocalDate(), Collectors.counting()));

		List<TicketTrendResponse> trends = new ArrayList<>();
		for (LocalDate date = startDate; !date.isAfter(today); date = date.plusDays(1)) {
			trends.add(new TicketTrendResponse(date,
					createdCounts.getOrDefault(date, 0L),
					resolvedCounts.getOrDefault(date, 0L)));
		}
		return trends;
	}

	@Override
	public List<MonthlyTicketStatusResponse> getMonthlyStatistics() {
		YearMonth currentMonth = YearMonth.now();
		YearMonth firstMonth = currentMonth.minusMonths(5);
		LocalDateTime start = firstMonth.atDay(1).atStartOfDay();
		LocalDateTime end = currentMonth.plusMonths(1).atDay(1).atStartOfDay();
		List<Ticket> createdTickets = ticketRepo.findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(start, end);
		List<Ticket> resolvedTickets = ticketRepo.findByResolvedAtGreaterThanEqualAndResolvedAtLessThan(start, end);
		Map<YearMonth, Long> createdCounts = createdTickets.stream().filter(t -> t.getCreatedAt() != null)
				.collect(Collectors.groupingBy(t -> YearMonth.from(t.getCreatedAt()), Collectors.counting()));

		Map<YearMonth, Long> resolvedCounts = resolvedTickets.stream().filter(t -> t.getResolvedAt() != null)
				.collect(Collectors.groupingBy(t -> YearMonth.from(t.getResolvedAt()), Collectors.counting()));

		Map<YearMonth, Long> unresolvedCounts = createdTickets.stream().filter(t -> t.getCreatedAt() != null)
				.filter(t -> t.getStatus() != Ticket.Status.RESOLVED && t.getStatus() != Ticket.Status.CLOSED)
				.collect(Collectors.groupingBy(t -> YearMonth.from(t.getCreatedAt()), Collectors.counting()));

		List<MonthlyTicketStatusResponse> statistics = new ArrayList<>();

		for (YearMonth month = firstMonth; !month.isAfter(currentMonth); month = month.plusMonths(1)) {
			statistics.add(new MonthlyTicketStatusResponse(month.getYear(),
					month.getMonthValue(),
					createdCounts.getOrDefault(month, 0L),
					resolvedCounts.getOrDefault(month, 0L),
					unresolvedCounts.getOrDefault(month, 0L)));
		}

		return statistics;
	}

	@Override
	public List<AgentPerformanceResponse> getAgentPerformance() {
		List<User> agents = userRepo.findByRoleAndActiveTrue(User.Role.AGENT);
	    List<AgentPerformanceResponse> performance = new ArrayList<>();
	    
	    for(User agent: agents) {
	    	List<Ticket> resolvedTickets = ticketRepo.findByResolvedBy_IdAndResolvedAtIsNotNull(agent.getId());
	    	double averageHours = calculateAverageResolutionHours(resolvedTickets);
	    	performance.add(new AgentPerformanceResponse(
	                agent.getId(),
	                agent.getName(),
	                resolvedTickets.size(),
	                averageHours
	        ));
	    }
		return performance.stream().sorted(Comparator.comparingLong(
                AgentPerformanceResponse::resolvedTickets)
				.reversed())
				.toList();
	}

	@Override
	public AverageResolutionTimeResponse getAverageResolutionTime() {
		List<Ticket> resolvedTickets = ticketRepo.findByResolvedAtIsNotNull();
		double averageHours = calculateAverageResolutionHours(resolvedTickets);
		long validCount = resolvedTickets.stream()
	            .filter(t -> t.getCreatedAt() != null)
	            .filter(t -> t.getResolvedAt() != null)
	            .filter(t -> !t.getResolvedAt().isBefore(t.getCreatedAt()))
	            .count();

		return new AverageResolutionTimeResponse(validCount, averageHours);
	}

}
