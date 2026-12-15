package sysops.survey.response;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Accepts and stores the survey responses a customer submits from their invitation link. */
@Service
public class SurveyResponseService {

    private final SurveyResponseRepository repository;

    public SurveyResponseService(SurveyResponseRepository repository) {
        this.repository = repository;
    }

    public Optional<SurveyResponse> submit(String token, List<String> answers) {
        if (!repository.invitationExists(token)) {
            return Optional.empty();
        }
        String submittedAt = Instant.now().toString();
        repository.insert(token, answers, submittedAt);
        return Optional.of(new SurveyResponse(token, answers, submittedAt));
    }

    public List<SurveyResponse> all() {
        return repository.findAll();
    }
}
