package sysops.ticketing.ticket_queue;

import org.springframework.stereotype.Service;
import sysops.ticketing.assignment.assign_expert.AssignmentRequest;
import sysops.ticketing.assignment.assign_expert.TicketAssignmentService;

/**
 * Places a ticket on the work queue tagged with the customer's location, then hands the message into
 * the Assignment subdomain. Per the ADL, Ticket Queue depends only on Ticket Assignment.
 */
@Service
public class TicketQueueService {

    private final TicketQueueRepository repository;
    private final TicketAssignmentService assignmentService;

    public TicketQueueService(TicketQueueRepository repository, TicketAssignmentService assignmentService) {
        this.repository = repository;
        this.assignmentService = assignmentService;
    }

    public void enqueue(EnqueueRequest message) {
        repository.enqueue(message.ticketId(), message.city(), message.state());
        AssignmentRequest assignmentRequest = new AssignmentRequest(
            message.ticketId(),
            message.customerName(),
            message.customerEmail(),
            message.city(),
            message.state(),
            message.description());
        assignmentService.assign(assignmentRequest);
        repository.markDispatched(message.ticketId());
    }
}
