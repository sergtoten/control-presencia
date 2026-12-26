package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.rules.MartProjection;
import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.model.event.OtherActivity;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsTest {

    private final InMemoryStore store = new InMemoryStore();
    private final MartProjector projector = new MartProjector(
            () -> List.of(new OtherActivity("1", Instant.parse("2026-12-14T09:00:00Z"),
                    Optional.of("org"), "ScheduleDefined")),
            store,
            new MartProjection(ZoneId.of("Atlantic/Canary")));

    @Test
    void anEventCountsOnlyOnce() {
        projector.catchUp();
        projector.catchUp();

        assertThat(store.applied).hasSize(1);
    }

    @Test
    void anEmployeeCannotReadTheSummaries() {
        GetAnalyticsUseCase analytics = new GetAnalyticsUseCase(
                (personId, organizationId) -> Optional.of("EMPLOYEE"), projector, store);
        Map<String, String> query = Map.of("callerId", UUID.randomUUID().toString(),
                "organizationId", UUID.randomUUID().toString(), "from", "2026-12-01", "to", "2026-12-31");

        UseCaseOutput output = (UseCaseOutput) analytics.execute(query::get);

        assertThat(output.status()).isEqualTo(403);
        assertThat(store.applied).isEmpty();
    }

    private static class InMemoryStore implements AnalyticsStore {

        private final Set<String> processed = new HashSet<>();
        private final List<MartChanges> applied = new ArrayList<>();

        @Override
        public Set<String> processedEventIds() {
            return new HashSet<>(processed);
        }

        @Override
        public void apply(String eventId, MartChanges changes) {
            processed.add(eventId);
            applied.add(changes);
        }

        @Override
        public List<AttendanceDay> attendance(String organizationId, LocalDate from, LocalDate to) {
            return List.of();
        }

        @Override
        public List<ActivityCount> activity(String organizationId, LocalDate from, LocalDate to) {
            return List.of();
        }

        @Override
        public List<IncidentCount> incidents(String organizationId, LocalDate from, LocalDate to) {
            return List.of();
        }
    }
}
