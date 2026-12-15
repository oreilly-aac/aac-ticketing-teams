package sysops.ticketing.assignment.customer_notification;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes the customer-notification email stub outbox for inspection. */
@RestController
@RequestMapping("/api/notifications")
public class CustomerNotificationController {

    private final CustomerNotificationService service;

    public CustomerNotificationController(CustomerNotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<SentNotification> outbox() {
        return service.outbox();
    }
}
