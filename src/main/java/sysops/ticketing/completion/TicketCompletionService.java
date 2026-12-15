package sysops.ticketing.completion;

import java.util.Optional;
import org.springframework.stereotype.Service;
import sysops.ticketing.assignment.expert_status.ExpertStatusService;

/**
 * Marks a ticket complete and frees its expert. Per the ADL, Ticket Completion depends only on
 * Expert Status.
 */
@Service
public class TicketCompletionService {

    private final TicketCompletionRepository repository;
    private final ExpertStatusService expertStatus;

    public TicketCompletionService(TicketCompletionRepository repository, ExpertStatusService expertStatus) {
        this.repository = repository;
        this.expertStatus = expertStatus;
    }

    public boolean complete(String ticketId) {
        Optional<Optional<String>> assignedExpert = repository.findAssignedExpert(ticketId);
        if (assignedExpert.isEmpty()) {
            return false;
        }
        repository.markComplete(ticketId);
        assignedExpert.get().ifPresent(expertStatus::markAvailable);
        return true;
    }
}
