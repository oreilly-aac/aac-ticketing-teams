package sysops.ticketing.assignment.expert_status;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Tracks expert availability: list experts, find an available expert by location, and flip status. */
@Service
public class ExpertStatusService {

    public static final String AVAILABLE = "available";
    public static final String ASSIGNED = "assigned";

    private final ExpertStatusRepository repository;

    public ExpertStatusService(ExpertStatusRepository repository) {
        this.repository = repository;
    }

    public List<Expert> list() {
        return repository.findAll();
    }

    public Optional<Expert> findAvailableByLocation(String city, String state) {
        return repository.findAvailableByLocation(city, state);
    }

    public void markAssigned(String expertId) {
        repository.updateStatus(expertId, ASSIGNED);
    }

    public void markAvailable(String expertId) {
        repository.updateStatus(expertId, AVAILABLE);
    }

    public boolean updateStatus(String expertId, String status) {
        return repository.updateStatus(expertId, status) > 0;
    }
}
