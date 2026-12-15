package sysops.ticketing.completion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import sysops.ticketing.assignment.expert_status.ExpertStatusService;

/** Unit tests using hand-rolled fakes (no bytecode-mocking library, so JDK-version independent). */
class TicketCompletionServiceTest {

    private static final class FakeRepository extends TicketCompletionRepository {
        Optional<Optional<String>> assignedExpert = Optional.empty();
        final List<String> completed = new ArrayList<>();

        FakeRepository() {
            super(null);
        }

        @Override
        public Optional<Optional<String>> findAssignedExpert(String ticketId) {
            return assignedExpert;
        }

        @Override
        public int markComplete(String ticketId) {
            completed.add(ticketId);
            return 1;
        }
    }

    private static final class FakeExpertStatus extends ExpertStatusService {
        final List<String> freed = new ArrayList<>();

        FakeExpertStatus() {
            super(null);
        }

        @Override
        public void markAvailable(String expertId) {
            freed.add(expertId);
        }
    }

    @Test
    void completesTicketAndFreesAssignedExpert() {
        FakeRepository repository = new FakeRepository();
        repository.assignedExpert = Optional.of(Optional.of("1"));
        FakeExpertStatus expertStatus = new FakeExpertStatus();
        TicketCompletionService service = new TicketCompletionService(repository, expertStatus);

        boolean completed = service.complete("T1");

        assertThat(completed).isTrue();
        assertThat(repository.completed).containsExactly("T1");
        assertThat(expertStatus.freed).containsExactly("1");
    }

    @Test
    void completesTicketWithNoExpertWithoutFreeingAnyone() {
        FakeRepository repository = new FakeRepository();
        repository.assignedExpert = Optional.of(Optional.empty());
        FakeExpertStatus expertStatus = new FakeExpertStatus();
        TicketCompletionService service = new TicketCompletionService(repository, expertStatus);

        boolean completed = service.complete("T2");

        assertThat(completed).isTrue();
        assertThat(repository.completed).containsExactly("T2");
        assertThat(expertStatus.freed).isEmpty();
    }

    @Test
    void returnsFalseWhenTicketMissing() {
        FakeRepository repository = new FakeRepository();
        repository.assignedExpert = Optional.empty();
        FakeExpertStatus expertStatus = new FakeExpertStatus();
        TicketCompletionService service = new TicketCompletionService(repository, expertStatus);

        boolean completed = service.complete("nope");

        assertThat(completed).isFalse();
        assertThat(repository.completed).isEmpty();
        assertThat(expertStatus.freed).isEmpty();
    }
}
