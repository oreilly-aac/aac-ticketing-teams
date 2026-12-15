package sysops.ticketing.assignment.assign_expert;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import sysops.ticketing.assignment.customer_notification.CustomerNotificationService;
import sysops.ticketing.assignment.expert_status.Expert;
import sysops.ticketing.assignment.expert_status.ExpertStatusService;
import sysops.ticketing.assignment.routing.TicketRoutingService;

/** Unit tests using hand-rolled fakes (no bytecode-mocking library, so JDK-version independent). */
class TicketAssignmentServiceTest {

    private final AssignmentRequest request =
        new AssignmentRequest("T1", "Alice", "alice@example.com", "Boulder", "CO", "screen cracked");

    private static final class FakeExpertStatus extends ExpertStatusService {
        Optional<Expert> available = Optional.empty();
        final List<String> assigned = new ArrayList<>();

        FakeExpertStatus() {
            super(null);
        }

        @Override
        public Optional<Expert> findAvailableByLocation(String city, String state) {
            return available;
        }

        @Override
        public void markAssigned(String expertId) {
            assigned.add(expertId);
        }
    }

    private static final class FakeRepository extends TicketAssignmentRepository {
        final List<String> recorded = new ArrayList<>();

        FakeRepository() {
            super(null);
        }

        @Override
        public void recordAssignment(String ticketId, String expertId) {
            recorded.add(ticketId + ":" + expertId);
        }
    }

    @Test
    void assignsExpertNotifiesAndRoutesWhenAvailableExpertExists() {
        FakeExpertStatus expertStatus = new FakeExpertStatus();
        expertStatus.available =
            Optional.of(new Expert("1", "William Richards", "Boulder", "CO", "wmrichards1@gmail.com", "available"));
        CustomerNotificationService notification = new CustomerNotificationService();
        TicketRoutingService routing = new TicketRoutingService();
        FakeRepository repository = new FakeRepository();
        TicketAssignmentService service =
            new TicketAssignmentService(expertStatus, notification, routing, repository);

        AssignmentResult result = service.assign(request);

        assertThat(result.assigned()).isTrue();
        assertThat(result.expertId()).isEqualTo("1");
        assertThat(expertStatus.assigned).containsExactly("1");
        assertThat(repository.recorded).containsExactly("T1:1");
        assertThat(notification.outbox()).hasSize(1);
        assertThat(notification.outbox().get(0).to()).isEqualTo("alice@example.com");
        assertThat(routing.outbox()).hasSize(1);
        assertThat(routing.outbox().get(0).to()).isEqualTo("wmrichards1@gmail.com");
    }

    @Test
    void returnsNoneAndTakesNoActionWhenNoExpertAvailable() {
        FakeExpertStatus expertStatus = new FakeExpertStatus();
        expertStatus.available = Optional.empty();
        CustomerNotificationService notification = new CustomerNotificationService();
        TicketRoutingService routing = new TicketRoutingService();
        FakeRepository repository = new FakeRepository();
        TicketAssignmentService service =
            new TicketAssignmentService(expertStatus, notification, routing, repository);

        AssignmentResult result = service.assign(request);

        assertThat(result.assigned()).isFalse();
        assertThat(expertStatus.assigned).isEmpty();
        assertThat(repository.recorded).isEmpty();
        assertThat(notification.outbox()).isEmpty();
        assertThat(routing.outbox()).isEmpty();
    }
}
