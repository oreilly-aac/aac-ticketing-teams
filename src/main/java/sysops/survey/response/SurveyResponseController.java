package sysops.survey.response;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for a customer to submit a survey from their link, and to inspect stored responses. */
@RestController
@RequestMapping("/api/survey-responses")
public class SurveyResponseController {

    private final SurveyResponseService service;

    public SurveyResponseController(SurveyResponseService service) {
        this.service = service;
    }

    @GetMapping
    public List<SurveyResponse> all() {
        return service.all();
    }

    @PostMapping("/{token}")
    public ResponseEntity<SurveyResponse> submit(@PathVariable String token,
                                                 @RequestBody SubmitResponseRequest request) {
        return service.submit(token, request.answers())
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
