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
        RecordClockForm form = RecordClockForm.from(input);
        return validateAndRecord(callerId, form);
    }

    private Output validateAndRecord(Optional<String> callerId, RecordClockForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> ClockViolationOutput.guard(() -> recordOrReject(callerId.get(),
                        form.organizationId().get(), form.code().get(), form.type().get(), form.origin().get())));
    }

    private Output recordOrReject(String callerId, String organizationId, String code, ClockType type, ClockOrigin origin) {
        try {
            return checkAndRecord(callerId, organizationId, code, type, origin);
        } catch (ClockRuleViolation violation) {
            publisher.publish(ClockEvents.rejected(clock.now(), callerId, organizationId, type, violation.getMessage()));
            throw violation;
        }
    }

    private Output checkAndRecord(String callerId, String organizationId, String code, ClockType type, ClockOrigin origin) {
        ClockAccessRules.validateMember(directory.roleOf(callerId, organizationId));
        validateCode(organizationId, code, clock.now());
        return recordAndRespond(callerId, organizationId, code, type, origin);
    }

    private void validateCode(String organizationId, String code, Instant now) {
        clockCodeStore.findBy(organizationId, code)
                .filter(found -> !found.isExpiredAt(now))
                .orElseThrow(InvalidCode::new);
    }

    private Output recordAndRespond(String callerId, String organizationId, String code, ClockType type, ClockOrigin origin) {
        Punch punch = appendPunch(callerId, organizationId, type, origin);
        publisher.publish(ClockEvents.recorded(punch));
        return UseCaseOutput.body(201, PunchView.of(punch));
    }

    private synchronized Punch appendPunch(String callerId, String organizationId, ClockType type, ClockOrigin origin) {
        ClockRules.validatePunch(punchStore.lastOf(organizationId, callerId), type);
        Punch punch = Punch.create(organizationId, callerId, type, clock.now(), origin);
        punchStore.save(punch);
        return punch;
    }
}
