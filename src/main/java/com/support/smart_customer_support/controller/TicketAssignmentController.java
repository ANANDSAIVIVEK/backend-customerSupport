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

import com.support.smart_customer_support.dto.AssignTicketRequest;
import com.support.smart_customer_support.entity.TicketAssignment;
import com.support.smart_customer_support.service.TicketAssignmentService;

@RestController
@RequestMapping("/api/assignments")
public class TicketAssignmentController {

	private final TicketAssignmentService assignmentService;

	public TicketAssignmentController(TicketAssignmentService assignmentService) {
		this.assignmentService = assignmentService;
	}

	 // ADMIN: Assign a ticket to an agent
	@PostMapping
	public TicketAssignment assignTicket(@RequestBody AssignTicketRequest request) {
		return assignmentService.assignTicket(request);
	}
	
	// 2. Get all assignments
    @GetMapping
    public List<TicketAssignment> getAllAssignments() {
        return assignmentService.getAllAssignments();
    }
    
    // 3. Get assignment by ID
    @GetMapping("/{id}")
    public TicketAssignment getAssignmentById(@PathVariable Long id) {
        return assignmentService.getAssignmentById(id);
    }
    
    // 4.ADMIN: Get assignments by particular agent
    @GetMapping("/agent/{agentId}")
    public List<TicketAssignment> getAssignmentsByAgent(@PathVariable Long agentId) {
        return assignmentService.getAssignmentsByAgent(agentId);
    }
    
    // 5. Get assignments by ticket
    @GetMapping("/ticket/{ticketId}")
    public List<TicketAssignment> getAssignmentsByTicket(@PathVariable Long ticketId) {
        return assignmentService.getAssignmentsByTicket(ticketId);
    }
    
 // AGENT: Get my own active assignments
    @GetMapping("/my")
    public List<TicketAssignment> getMyAssignments() {
        return assignmentService.getMyAssignment();
    }
    
 // 6. Update assignment
    @PutMapping("/{id}")
    public TicketAssignment updateAssignment(
            @PathVariable Long id,
            @RequestBody AssignTicketRequest  request) {
        return assignmentService.updateAssignment(id, request);
    }
    
 // 7. ADMIN: Deactivate an assignment
    @DeleteMapping("/{id}")
    public String deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return "Assignment deactivated successfully: " + id;
    }
}
