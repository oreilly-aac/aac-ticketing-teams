package sysops.survey.template;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistence for reusable survey templates. Questions are stored newline-delimited in one column. */
@Repository
public class SurveyTemplateRepository {

    private static final String DELIMITER = "\n";

    private final JdbcTemplate jdbc;

    public SurveyTemplateRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void upsert(String id, String name, List<String> questions) {
        jdbc.update(
            "INSERT INTO survey_templates (id, name, questions) VALUES (?, ?, ?) "
                + "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, questions = EXCLUDED.questions",
            id, name, String.join(DELIMITER, questions));
    }

    public Optional<SurveyTemplate> findById(String id) {
        return jdbc.query("SELECT id, name, questions FROM survey_templates WHERE id = ?",
                (rs, n) -> map(rs.getString("id"), rs.getString("name"), rs.getString("questions")), id)
            .stream().findFirst();
    }

    public List<SurveyTemplate> findAll() {
        return jdbc.query("SELECT id, name, questions FROM survey_templates ORDER BY id",
            (rs, n) -> map(rs.getString("id"), rs.getString("name"), rs.getString("questions")));
    }

    private static SurveyTemplate map(String id, String name, String questions) {
        List<String> list = (questions == null || questions.isBlank())
            ? List.of() : List.of(questions.split(DELIMITER));
        return new SurveyTemplate(id, name, list);
    }
}
