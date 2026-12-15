package sysops.survey.response;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistence for submitted survey responses. Answers are stored newline-delimited in one column. */
@Repository
public class SurveyResponseRepository {

    private static final String DELIMITER = "\n";

    private final JdbcTemplate jdbc;

    public SurveyResponseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean invitationExists(String token) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM survey_invitations WHERE token = ?", Integer.class, token);
        return count != null && count > 0;
    }

    public void insert(String token, List<String> answers, String submittedAt) {
        jdbc.update("INSERT INTO survey_responses (token, answers, submitted_at) VALUES (?, ?, ?)",
            token, String.join(DELIMITER, answers), submittedAt);
    }

    public List<SurveyResponse> findAll() {
        return jdbc.query("SELECT token, answers, submitted_at FROM survey_responses ORDER BY submitted_at",
            (rs, n) -> {
                String answers = rs.getString("answers");
                List<String> list = (answers == null || answers.isBlank())
                    ? List.of() : List.of(answers.split(DELIMITER));
                return new SurveyResponse(rs.getString("token"), list, rs.getString("submitted_at"));
            });
    }
}
