package sysops.ticketing.completion;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistence for completing tickets. */
@Repository
public class TicketCompletionRepository {

    private final JdbcTemplate jdbc;

    public TicketCompletionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Returns the assigned expert id for a ticket, or empty if the ticket does not exist. */
    public Optional<Optional<String>> findAssignedExpert(String ticketId) {
        return jdbc.query("SELECT expert_id FROM tickets WHERE id = ?",
                (rs, n) -> Optional.ofNullable(rs.getString("expert_id")), ticketId)
            .stream().findFirst();
    }

    public int markComplete(String ticketId) {
        return jdbc.update("UPDATE tickets SET status = 'COMPLETED' WHERE id = ?", ticketId);
    }
}
