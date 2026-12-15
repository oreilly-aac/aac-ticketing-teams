package sysops.ticketing.assignment.routing;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes the ticket-routing email stub outbox for inspection. */
@RestController
@RequestMapping("/api/routing/outbox")
public class TicketRoutingController {

    private final TicketRoutingService service;

    public TicketRoutingController(TicketRoutingService service) {
        this.service = service;
    }

    @GetMapping
    public List<RoutedTicket> outbox() {
        return service.outbox();
    }
}
