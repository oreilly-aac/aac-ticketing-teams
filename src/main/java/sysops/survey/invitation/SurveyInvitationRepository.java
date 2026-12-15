package sysops.survey.invitation;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistence for survey invitations, plus a read of the ticket's customer email to address them. */
@Repository
public class SurveyInvitationRepository {

    private final JdbcTemplate jdbc;

    public SurveyInvitationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Looks up the customer email recorded on a completed ticket, or empty if the ticket is unknown. */
    public Optional<String> findCustomerEmail(String ticketId) {
        return jdbc.query("SELECT customer_email FROM tickets WHERE id = ?",
                (rs, n) -> rs.getString("customer_email"), ticketId)
            .stream().findFirst();
    }

    public void insert(String token, String ticketId, String customerEmail, String link, String sentAt) {
        jdbc.update(
            "INSERT INTO survey_invitations (token, ticket_id, customer_email, link, sent_at) "
                + "VALUES (?, ?, ?, ?, ?)",
            token, ticketId, customerEmail, link, sentAt);
    }

    public Optional<SurveyInvitation> findByToken(String token) {
        return jdbc.query(
                "SELECT token, ticket_id, customer_email, link, sent_at FROM survey_invitations WHERE token = ?",
                SurveyInvitationRepository::map, token)
            .stream().findFirst();
    }

    public List<SurveyInvitation> findAll() {
        return jdbc.query(
            "SELECT token, ticket_id, customer_email, link, sent_at FROM survey_invitations ORDER BY sent_at",
            SurveyInvitationRepository::map);
    }

    private static SurveyInvitation map(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new SurveyInvitation(
            rs.getString("token"), rs.getString("ticket_id"), rs.getString("customer_email"),
            rs.getString("link"), String.valueOf(rs.getString("sent_at")));
    }
}
