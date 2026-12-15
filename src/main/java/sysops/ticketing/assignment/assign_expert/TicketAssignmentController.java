package sysops.ticketing.assignment.assign_expert;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint to (re)trigger assignment of an existing ticket to an available expert. */
@RestController
@RequestMapping("/api/tickets")
public class TicketAssignmentController {

    private final TicketAssignmentService service;

    public TicketAssignmentController(TicketAssignmentService service) {
        this.service = service;
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<AssignmentResult> assign(@PathVariable String id) {
        return service.assignExisting(id)
            .map(result -> result.assigned()
                ? ResponseEntity.ok(result)
                : ResponseEntity.status(409).body(result))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
