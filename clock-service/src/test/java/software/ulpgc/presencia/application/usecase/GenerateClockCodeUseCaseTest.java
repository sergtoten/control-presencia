package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockCode;
import software.ulpgc.presencia.application.model.event.ClockCodeGenerated;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryCodes;
import software.ulpgc.presencia.application.usecase.Doubles.MovableClock;
import software.ulpgc.presencia.application.usecase.support.CodeView;

import java.util.ArrayDeque;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class GenerateClockCodeUseCaseTest {

    private final MovableClock clock = new MovableClock();
    private final InMemoryCodes codes = new InMemoryCodes();
    private final Events events = new Events();
    private final ArrayDeque<String> generated = new ArrayDeque<>(List.of("111111", "222222"));
    private final GenerateClockCodeUseCase useCase =
            new GenerateClockCodeUseCase(clock, directory(), codes, generated::pop, events);

    private UseCase.Output generate(String caller) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG));
    }

    @Test
    void anAdminGetsACodeThatLastsSixtySeconds() {
        UseCase.Output output = generate(ADMIN);
        assertThat(output.status()).isEqualTo(201);
        assertThat(output.body()).isEqualTo(new CodeView("111111", "2027-01-05T10:01:00Z"));
        assertThat(codes.findBy(ORG, "111111")).isPresent();
    }

    @Test
    void aManagerCanGenerateACode() {
        assertThat(generate(MANAGER).status()).isEqualTo(201);
    }

    @Test
    void anEmployeeCannotGenerateACode() {
        assertThat(generate(EMPLOYEE).status()).isEqualTo(403);
        assertThat(codes.size()).isZero();
        assertThat(events.published()).isEmpty();
    }

    @Test
    void someoneOutsideTheOrganizationCannotGenerateACode() {
        assertThat(generate(STRANGER).status()).isEqualTo(403);
    }

    @Test
    void rejectsARequestWithoutCaller() {
        assertThat(useCase.execute(Inputs.of("organizationId", ORG)).status()).isEqualTo(401);
    }

    @Test
    void generatesAnotherCodeWhenTheFirstOneIsTaken() {
        codes.save(ClockCode.create("111111", ORG, clock.now()));
        assertThat(((CodeView) generate(ADMIN).body()).code()).isEqualTo("222222");
    }

    @Test
    void publishesWhoGeneratedTheCode() {
        generate(ADMIN);
        assertThat(events.published()).singleElement()
                .isInstanceOfSatisfying(ClockCodeGenerated.class, event -> assertThat(event.personId()).isEqualTo(ADMIN));
    }
}
