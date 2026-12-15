package sysops.ticketing.creation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import sysops.ticketing.ticket_queue.EnqueueRequest;
import sysops.ticketing.ticket_queue.TicketQueueService;

/**
 * Creates tickets and places them on the work queue. Per the ADL, Ticket Creation depends only on
 * Ticket Queue; it hands off the customer's location and contact details on the queue message.
 */
@Service
public class TicketCreationService {

    private final TicketCreationRepository repository;
    private final TicketQueueService queue;

    public TicketCreationService(TicketCreationRepository repository, TicketQueueService queue) {
        this.repository = repository;
        this.queue = queue;
    }

    public String create(CreateTicketRequest request) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        repository.insert(id, request.customerId(), request.customerName(), request.customerEmail(),
            request.description(), request.city(), request.state());
        queue.enqueue(new EnqueueRequest(id, request.customerName(), request.customerEmail(),
            request.city(), request.state(), request.description()));
        return id;
    }

    public List<TicketView> list() {
        return repository.findAll();
    }

    public Optional<TicketView> get(String id) {
        return repository.findById(id);
    }
}
