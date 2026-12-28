package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.ClockRuleViolation;
import software.ulpgc.presencia.application.domain.exception.InvalidCode;
import software.ulpgc.presencia.application.domain.rules.ClockAccessRules;
import software.ulpgc.presencia.application.domain.rules.ClockRules;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ClockCodeStore;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.*;
import software.ulpgc.presencia.application.usecase.support.ClockEvents;
import software.ulpgc.presencia.application.usecase.support.ClockViolationOutput;
import software.ulpgc.presencia.application.usecase.support.PunchView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Instant;
import java.util.Optional;

public class RecordClockUseCase implements UseCase {
    private final Clock clock;
    private final MembershipDirectory directory;
    private final ClockCodeStore clockCodeStore;
    private final PunchStore punchStore;
    private final EventPublisher publisher;

    public RecordClockUseCase(Clock clock, MembershipDirectory directory, ClockCodeStore clockCodeStore, PunchStore punchStore, EventPublisher publisher) {
        this.clock = clock;
        this.directory = directory;
        this.clockCodeStore = clockCodeStore;
        this.punchStore = punchStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> code = CodeReader.from(input);
        Optional<ClockType> type = ClockTypeReader.from(input);
        Optional<ClockOrigin> origin = ClockOriginReader.from(input);
        return validateAndRecord(callerId, organizationId, code, type, origin);
    }

    private Output validateAndRecord(Optional<String> callerId, Optional<String> organizationId, Optional<String> code,
            Optional<ClockType> type, Optional<ClockOrigin> origin) {
        return RequiredInput.check(
                callerId, RequiredInput.field("organizationId", organizationId)
                        , RequiredInput.field("code", code)
                        , RequiredInput.field("type", type)
                        , RequiredInput.field("origin", origin))
                .orElseGet(() -> ClockViolationOutput.guard(() ->
                        recordPunch(callerId.get(), organizationId.get(), code.get(), type.get(), origin.get())));
    }

    private Output recordPunch(String callerId, String organizationId, String code, ClockType type, ClockOrigin origin) {
        try {
            return saveAndRespond(callerId, organizationId, code, type, origin);
        } catch (ClockRuleViolation violation) {
            publisher.publish(ClockEvents.rejected(clock.now(), callerId, organizationId, type, violation.getMessage()));
            throw violation;
        }
    }

    private Output saveAndRespond(String callerId, String organizationId, String code, ClockType type, ClockOrigin origin) {
        ClockAccessRules.validateMember(directory.roleOf(callerId, organizationId));
        checkCode(organizationId, code, clock.now());
        Punch punch = savePunch(callerId, organizationId, type, origin);
        publisher.publish(ClockEvents.recorded(punch));
        return UseCaseOutput.body(201, PunchView.of(punch));
    }

    // Reading the last punch and saving the new one cannot interleave, or two requests at once would both be accepted.
    private synchronized Punch savePunch(String callerId, String organizationId, ClockType type, ClockOrigin origin) {
        ClockRules.validatePunch(punchStore.lastOf(organizationId, callerId), type);
        Punch punch = Punch.create(organizationId, callerId, type, clock.now(), origin);
        punchStore.save(punch);
        return punch;
    }

    private void checkCode(String organizationId, String code, Instant now) {
        clockCodeStore.findBy(organizationId, code)
                .filter(found -> !found.isExpiredAt(now))
                .orElseThrow(InvalidCode::new);
    }
}
