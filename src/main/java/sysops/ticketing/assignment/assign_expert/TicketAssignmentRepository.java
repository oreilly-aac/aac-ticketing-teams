package sysops.ticketing.assignment.assign_expert;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Writes the assignment result onto the ticket and reads the details needed to (re)assign a ticket.
 * All location and customer-contact fields are read from the ticket row, never from the Customer domain.
 */
@Repository
public class TicketAssignmentRepository {

    private static final RowMapper<AssignmentRequest> MAPPER = (rs, n) -> new AssignmentRequest(
        rs.getString("id"),
        rs.getString("customer_name"),
        rs.getString("customer_email"),
        rs.getString("city"),
        rs.getString("state"),
        rs.getString("description"));

    private final JdbcTemplate jdbc;

    public TicketAssignmentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<AssignmentRequest> findForAssignment(String ticketId) {
        return jdbc.query(
                "SELECT id, customer_name, customer_email, city, state, description FROM tickets WHERE id = ?",
                MAPPER, ticketId)
            .stream().findFirst();
    }

    public void recordAssignment(String ticketId, String expertId) {
        jdbc.update("UPDATE tickets SET expert_id = ?, status = 'ASSIGNED' WHERE id = ?", expertId, ticketId);
    }
}
