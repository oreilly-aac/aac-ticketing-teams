package sysops.ticketing.creation;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** Persistence for creating and reading tickets. */
@Repository
public class TicketCreationRepository {

    private static final RowMapper<TicketView> MAPPER = (rs, n) -> new TicketView(
        rs.getString("id"),
        rs.getString("customer_id"),
        rs.getString("description"),
        rs.getString("city"),
        rs.getString("state"),
        rs.getString("status"),
        rs.getString("expert_id"));

    private final JdbcTemplate jdbc;

    public TicketCreationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String id, String customerId, String customerName, String customerEmail,
                       String description, String city, String state) {
        jdbc.update(
            "INSERT INTO tickets (id, customer_id, customer_name, customer_email, description, city, state, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'QUEUED')",
            id, customerId, customerName, customerEmail, description, city, state);
    }

    public List<TicketView> findAll() {
        return jdbc.query(
            "SELECT id, customer_id, description, city, state, status, expert_id FROM tickets ORDER BY created_at DESC",
            MAPPER);
    }

    public Optional<TicketView> findById(String id) {
        return jdbc.query(
                "SELECT id, customer_id, description, city, state, status, expert_id FROM tickets WHERE id = ?",
                MAPPER, id)
            .stream().findFirst();
    }
}
