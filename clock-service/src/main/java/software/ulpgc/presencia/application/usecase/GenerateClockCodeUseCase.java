package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ClockAccessRules;
import software.ulpgc.presencia.application.usecase.support.ClockViolationOutput;
import software.ulpgc.presencia.application.usecase.support.CodeView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.model.ClockCode;
import software.ulpgc.presencia.application.model.event.ClockCodeGenerated;
import software.ulpgc.presencia.application.model.event.ClockEvent;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ClockCodeStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.ports.system.CodeGenerator;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Optional;
import java.util.UUID;

public class GenerateClockCodeUseCase implements UseCase {

    private final Clock clock;
    private final MembershipDirectory directory;
    private final ClockCodeStore store;
    private final CodeGenerator generator;
    private final EventPublisher publisher;

    public GenerateClockCodeUseCase(Clock clock, MembershipDirectory directory, ClockCodeStore store, CodeGenerator generator, EventPublisher publisher) {
        this.clock = clock;
        this.directory = directory;
        this.store = store;
        this.generator = generator;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        return RequiredInput.check(callerId, RequiredInput.field("organizationId", organizationId))
                .orElseGet(() -> ClockViolationOutput.guard(() -> generate(callerId.get(), organizationId.get())));
    }

    private Output generate(String callerId, String organizationId) {
        Optional<String> role = directory.roleOf(callerId, organizationId);
        ClockAccessRules.validateGenerate(role);
        return saveAndRespond(newCode(organizationId), callerId);
    }

    private ClockCode newCode(String organizationId) {
        return ClockCode.create(generator.generateCode(), organizationId, clock.now());
    }

    private Output saveAndRespond(ClockCode code, String callerId) {
        while (!store.save(code)) code = newCode(code.organizationId());
        publisher.publish(clockCodeGenerated(code, callerId));
        return UseCaseOutput.body(201, CodeView.of(code));
    }

    private ClockEvent clockCodeGenerated(ClockCode code, String callerId) {
        return new ClockCodeGenerated(UUID.randomUUID().toString(), clock.now(), callerId, code.organizationId(), code.expiresAt());
    }
}
