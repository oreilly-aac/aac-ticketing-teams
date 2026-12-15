package sysops.survey.template;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints to manage reusable survey templates. */
@RestController
@RequestMapping("/api/survey-templates")
public class SurveyTemplateController {

    private final SurveyTemplateService service;

    public SurveyTemplateController(SurveyTemplateService service) {
        this.service = service;
    }

    @GetMapping
    public List<SurveyTemplate> list() {
        return service.list();
    }

    @PostMapping
    public SurveyTemplate create(@RequestBody SaveTemplateRequest request) {
        return service.create(request.name(), request.questions());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SurveyTemplate> edit(@PathVariable String id, @RequestBody SaveTemplateRequest request) {
        return service.edit(id, request.name(), request.questions())
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
