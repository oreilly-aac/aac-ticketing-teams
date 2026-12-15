package sysops.customer.registration;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistence for creating customer records. Owns only the write path for registration. */
@Repository
public class CustomerRegistrationRepository {

    private final JdbcTemplate jdbc;

    public CustomerRegistrationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String id, String name, String city, String state, String email) {
        jdbc.update(
            "INSERT INTO customers (id, name, city, state, email) VALUES (?, ?, ?, ?, ?)",
            id, name, city, state, email);
    }
}
