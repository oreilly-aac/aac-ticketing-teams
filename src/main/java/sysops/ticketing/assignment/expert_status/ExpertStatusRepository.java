package sysops.ticketing.assignment.expert_status;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** Persistence for experts and their availability status. */
@Repository
public class ExpertStatusRepository {

    private static final RowMapper<Expert> MAPPER = (rs, n) -> new Expert(
        rs.getString("id"),
        rs.getString("name"),
        rs.getString("city"),
        rs.getString("state"),
        rs.getString("email"),
        rs.getString("status"));

    private final JdbcTemplate jdbc;

    public ExpertStatusRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Expert> findAll() {
        return jdbc.query("SELECT id, name, city, state, email, status FROM experts ORDER BY id", MAPPER);
    }

    public Optional<Expert> findById(String id) {
        return jdbc.query("SELECT id, name, city, state, email, status FROM experts WHERE id = ?", MAPPER, id)
            .stream().findFirst();
    }

    /** Prefer an available expert in the same city and state, then same state, then any available. */
    public Optional<Expert> findAvailableByLocation(String city, String state) {
        List<Expert> byCity = jdbc.query(
            "SELECT id, name, city, state, email, status FROM experts "
                + "WHERE status = 'available' AND lower(city) = lower(?) AND lower(state) = lower(?) ORDER BY id",
            MAPPER, city, state);
        if (!byCity.isEmpty()) {
            return Optional.of(byCity.get(0));
        }
        List<Expert> byState = jdbc.query(
            "SELECT id, name, city, state, email, status FROM experts "
                + "WHERE status = 'available' AND lower(state) = lower(?) ORDER BY id",
            MAPPER, state);
        if (!byState.isEmpty()) {
            return Optional.of(byState.get(0));
        }
        List<Expert> any = jdbc.query(
            "SELECT id, name, city, state, email, status FROM experts WHERE status = 'available' ORDER BY id",
            MAPPER);
        return any.stream().findFirst();
    }

    public int updateStatus(String id, String status) {
        return jdbc.update("UPDATE experts SET status = ? WHERE id = ?", status, id);
    }

    public void seed(String id, String name, String city, String state, String email, String status) {
        jdbc.update(
            "INSERT INTO experts (id, name, city, state, email, status) VALUES (?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (id) DO NOTHING",
            id, name, city, state, email, status);
    }
}
