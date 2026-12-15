package sysops.ticketing.completion;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint to mark a ticket complete. */
@RestController
@RequestMapping("/api/tickets")
public class TicketCompletionController {

    private final TicketCompletionService service;
    private final ApplicationEventPublisher events;

    public TicketCompletionController(TicketCompletionService service, ApplicationEventPublisher events) {
        this.service = service;
        this.events = events;
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable String id) {
        if (!service.complete(id)) {
            return ResponseEntity.notFound().build();
        }
        events.publishEvent(new TicketCompletedEvent(id));
        return ResponseEntity.noContent().build();
    }
}
