package sysops.ticketing.assignment.assign_expert;

import java.util.Optional;
import org.springframework.stereotype.Service;
import sysops.ticketing.assignment.customer_notification.CustomerNotificationService;
import sysops.ticketing.assignment.expert_status.Expert;
import sysops.ticketing.assignment.expert_status.ExpertStatusService;
import sysops.ticketing.assignment.routing.TicketRoutingService;

/**
 * Matches an available expert to a ticket by location, records the assignment, flips the expert's
 * status, notifies the customer, and routes the ticket to the expert. Depends only on the three
 * sibling Assignment components the ADL permits: Customer Notification, Ticket Routing, Expert Status.
 */
@Service
public class TicketAssignmentService {

    private final ExpertStatusService expertStatus;
    private final CustomerNotificationService customerNotification;
    private final TicketRoutingService ticketRouting;
    private final TicketAssignmentRepository repository;

    public TicketAssignmentService(
            ExpertStatusService expertStatus,
            CustomerNotificationService customerNotification,
            TicketRoutingService ticketRouting,
            TicketAssignmentRepository repository) {
        this.expertStatus = expertStatus;
        this.customerNotification = customerNotification;
        this.ticketRouting = ticketRouting;
        this.repository = repository;
    }

    public AssignmentResult assign(AssignmentRequest request) {
        Optional<Expert> match = expertStatus.findAvailableByLocation(request.city(), request.state());
        if (match.isEmpty()) {
            return AssignmentResult.none();
        }
        Expert expert = match.get();
        expertStatus.markAssigned(expert.id());
        repository.recordAssignment(request.ticketId(), expert.id());
        customerNotification.notifyAssigned(request.customerEmail(), request.ticketId(), expert.name());
        ticketRouting.routeToExpert(expert.email(), request.ticketId(), request.description());
        return new AssignmentResult(true, expert.id(), expert.name());
    }

    /** Re-attempt assignment for an existing ticket, reading its details from the ticket row. */
    public Optional<AssignmentResult> assignExisting(String ticketId) {
        return repository.findForAssignment(ticketId).map(this::assign);
    }
}
