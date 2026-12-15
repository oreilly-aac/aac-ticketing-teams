package sysops.ticketing.assignment.customer_notification;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Emails the customer that an expert has been assigned. Email delivery is a stub: it logs the
 * message and records it in an in-memory outbox. Replace with a real SMTP sender in production.
 */
@Service
public class CustomerNotificationService {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerNotificationService.class);

    private final List<SentNotification> outbox = new CopyOnWriteArrayList<>();

    public void notifyAssigned(String customerEmail, String ticketId, String expertName) {
        String subject = "Your Sysops Squad ticket " + ticketId + " has an expert assigned";
        String body = "Hello, expert " + expertName + " has been assigned to ticket " + ticketId + ".";
        LOG.info("[EMAIL->customer] to={} subject={}", customerEmail, subject);
        outbox.add(new SentNotification(customerEmail, subject, body, Instant.now().toString()));
    }

    public List<SentNotification> outbox() {
        return List.copyOf(outbox);
    }
}
