package sysops.survey.template;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Creates and edits reusable survey templates. */
@Service
public class SurveyTemplateService {

    private final SurveyTemplateRepository repository;

    public SurveyTemplateService(SurveyTemplateRepository repository) {
        this.repository = repository;
    }

    public SurveyTemplate create(String name, List<String> questions) {
        String id = UUID.randomUUID().toString();
        repository.upsert(id, name, questions);
        return new SurveyTemplate(id, name, questions);
    }

    public Optional<SurveyTemplate> edit(String id, String name, List<String> questions) {
        if (repository.findById(id).isEmpty()) {
            return Optional.empty();
        }
        repository.upsert(id, name, questions);
        return Optional.of(new SurveyTemplate(id, name, questions));
    }

    public List<SurveyTemplate> list() {
        return repository.findAll();
    }

    public Optional<SurveyTemplate> find(String id) {
        return repository.findById(id);
    }
}
