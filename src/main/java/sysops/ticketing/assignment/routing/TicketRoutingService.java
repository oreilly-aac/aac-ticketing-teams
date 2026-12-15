package sysops.ticketing.assignment.routing;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Routes ("uploads") a ticket to the expert's mobile device. Stubbed by emailing the expert.
 * Email delivery is a stub: it logs the message and records it in an in-memory outbox.
 */
@Service
public class TicketRoutingService {

    private static final Logger LOG = LoggerFactory.getLogger(TicketRoutingService.class);

    private final List<RoutedTicket> outbox = new CopyOnWriteArrayList<>();

    public void routeToExpert(String expertEmail, String ticketId, String description) {
        String subject = "New ticket " + ticketId + " routed to your device";
        String body = "Ticket " + ticketId + ": " + description;
        LOG.info("[EMAIL->expert] to={} subject={}", expertEmail, subject);
        outbox.add(new RoutedTicket(expertEmail, subject, body, Instant.now().toString()));
    }

    public List<RoutedTicket> outbox() {
        return List.copyOf(outbox);
    }
}
