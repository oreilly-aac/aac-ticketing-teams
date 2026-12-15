package sysops.ticketing.ticket_queue;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persists work-queue entries, tagged with the customer's location. */
@Repository
public class TicketQueueRepository {

    private final JdbcTemplate jdbc;

    public TicketQueueRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void enqueue(String ticketId, String city, String state) {
        jdbc.update("INSERT INTO ticket_queue (ticket_id, city, state, dispatched) VALUES (?, ?, ?, FALSE)",
            ticketId, city, state);
    }

    public void markDispatched(String ticketId) {
        jdbc.update("UPDATE ticket_queue SET dispatched = TRUE WHERE ticket_id = ?", ticketId);
    }
}
