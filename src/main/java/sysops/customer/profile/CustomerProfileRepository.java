package sysops.customer.profile;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** Persistence for reading and updating customer profiles. */
@Repository
public class CustomerProfileRepository {

    private static final RowMapper<CustomerView> MAPPER = (rs, n) -> new CustomerView(
        rs.getString("id"),
        rs.getString("name"),
        rs.getString("city"),
        rs.getString("state"),
        rs.getString("email"));

    private final JdbcTemplate jdbc;

    public CustomerProfileRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CustomerView> findAll() {
        return jdbc.query("SELECT id, name, city, state, email FROM customers ORDER BY name", MAPPER);
    }

    public Optional<CustomerView> findById(String id) {
        return jdbc.query("SELECT id, name, city, state, email FROM customers WHERE id = ?", MAPPER, id)
            .stream().findFirst();
    }

    public int update(String id, String name, String city, String state, String email) {
        return jdbc.update(
            "UPDATE customers SET name = ?, city = ?, state = ?, email = ? WHERE id = ?",
            name, city, state, email, id);
    }
}
