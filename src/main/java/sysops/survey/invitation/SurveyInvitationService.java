package sysops.survey.invitation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import sysops.ticketing.completion.TicketCompletedEvent;

/**
 * When a ticket is completed, emails the customer a link to a satisfaction survey. Email delivery is
 * a stub: it logs the message and records the invitation. The listener reacts to the completion event
 * so Ticket Completion never depends on the survey domain.
 */
@Service
public class SurveyInvitationService {

    private static final Logger LOG = LoggerFactory.getLogger(SurveyInvitationService.class);
    private static final String BASE_URL = "https://sysops.example.com/survey/";

    private final SurveyInvitationRepository repository;

    public SurveyInvitationService(SurveyInvitationRepository repository) {
        this.repository = repository;
    }

    @EventListener
    public Optional<SurveyInvitation> onTicketCompleted(TicketCompletedEvent event) {
        return invite(event.ticketId());
    }

    public Optional<SurveyInvitation> invite(String ticketId) {
        Optional<String> email = repository.findCustomerEmail(ticketId);
        if (email.isEmpty()) {
            return Optional.empty();
        }
        String token = UUID.randomUUID().toString();
        String link = BASE_URL + token;
        String sentAt = Instant.now().toString();
        repository.insert(token, ticketId, email.get(), link, sentAt);
        LOG.info("[EMAIL->customer] to={} subject=How did we do? link={}", email.get(), link);
        return Optional.of(new SurveyInvitation(token, ticketId, email.get(), link, sentAt));
    }

    public List<SurveyInvitation> invitations() {
        return repository.findAll();
    }
}
