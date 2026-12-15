package sysops.survey.invitation;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes the survey-invitation email stub outbox for inspection. */
@RestController
@RequestMapping("/api/survey-invitations")
public class SurveyInvitationController {

    private final SurveyInvitationService service;

    public SurveyInvitationController(SurveyInvitationService service) {
        this.service = service;
    }

    @GetMapping
    public List<SurveyInvitation> invitations() {
        return service.invitations();
    }
}
