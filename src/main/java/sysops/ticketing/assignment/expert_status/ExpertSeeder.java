package sysops.ticketing.assignment.expert_status;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Seeds one or two field experts on startup (idempotent). Expert 1 is routed to per the spec. */
@Component
public class ExpertSeeder implements CommandLineRunner {

    private final ExpertStatusRepository repository;

    public ExpertSeeder(ExpertStatusRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        repository.seed("1", "William Richards", "Boulder", "CO", "wmrichards1@gmail.com", ExpertStatusService.AVAILABLE);
        repository.seed("2", "Maria Lopez", "Denver", "CO", "mlopez@example.com", ExpertStatusService.AVAILABLE);
    }
}
