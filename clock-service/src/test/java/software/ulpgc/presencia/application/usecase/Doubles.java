package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockCode;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.model.event.ClockEvent;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ClockCodeStore;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Doubles {

    public static final String ORG = "00000000-0000-0000-0000-0000000000a0";
    public static final String ADMIN = "00000000-0000-0000-0000-0000000000a1";
    public static final String MANAGER = "00000000-0000-0000-0000-0000000000b1";
    public static final String EMPLOYEE = "00000000-0000-0000-0000-0000000000e1";
    public static final String EMPLOYEE_2 = "00000000-0000-0000-0000-0000000000e2";
    public static final String STRANGER = "00000000-0000-0000-0000-0000000000f1";

    private Doubles() {
    }

    public static MembershipDirectory directory() {
        Map<String, String> roles = Map.of(ADMIN, "ADMIN", MANAGER, "MANAGER", EMPLOYEE, "EMPLOYEE", EMPLOYEE_2, "EMPLOYEE");
        return (personId, organizationId) -> Optional.ofNullable(roles.get(personId));
    }

    public static String error(UseCase.Output output) {
        return ((UseCaseOutput.ErrorBody) output.body()).error();
    }

    public static final class MovableClock implements Clock {
        private Instant now = Instant.parse("2027-01-05T10:00:00Z");

        @Override
        public Instant now() {
            return now;
        }

        public void set(String instant) {
            now = Instant.parse(instant);
        }

        public void advance(Duration duration) {
            now = now.plus(duration);
        }
    }

    public static final class InMemoryCodes implements ClockCodeStore {
        private final Map<String, ClockCode> codes = new HashMap<>();

        @Override
        public boolean save(ClockCode code) {
            return codes.putIfAbsent(code.organizationId() + code.code(), code) == null;
        }

        @Override
        public Optional<ClockCode> findBy(String organizationId, String code) {
            return Optional.ofNullable(codes.get(organizationId + code));
        }

        @Override
        public void delete(String organizationId, String code) {
            codes.remove(organizationId + code);
        }

        public int size() {
            return codes.size();
        }
    }

    public static final class InMemoryPunches implements PunchStore {
        private final List<Punch> punches = new ArrayList<>();

        @Override
        public boolean save(Punch punch) {
            return punches.add(punch);
        }

        @Override
        public Optional<Punch> lastOf(String organizationId, String personId) {
            return of(organizationId, personId).stream().max(Comparator.comparing(Punch::occurredAt));
        }

        @Override
        public List<Punch> punchOf(String organizationId, String personId, Instant from, Instant to) {
            return of(organizationId, personId).stream()
                    .filter(punch -> !punch.occurredAt().isBefore(from) && punch.occurredAt().isBefore(to))
                    .sorted(Comparator.comparing(Punch::occurredAt))
                    .toList();
        }

        public List<Punch> all() {
            return punches;
        }

        private List<Punch> of(String organizationId, String personId) {
            return punches.stream()
                    .filter(punch -> punch.organizationId().equals(organizationId) && punch.personId().equals(personId))
                    .toList();
        }
    }

    public static final class Events implements EventPublisher {
        private final List<ClockEvent> published = new ArrayList<>();

        @Override
        public void publish(ClockEvent event) {
            published.add(event);
        }

        public List<ClockEvent> published() {
            return published;
        }
    }
}
