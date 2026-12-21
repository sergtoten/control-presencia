package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.Doubles.InMemorySchedules;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class ListSchedulesUseCaseTest {

    private final InMemorySchedules schedules = new InMemorySchedules();
    private final ListSchedulesUseCase useCase = new ListSchedulesUseCase(directory(), schedules);

    @Test
    void anyMemberSeesTheSchedules() {
        schedules.save(office(), ADMIN);
        UseCase.Output output = useCase.execute(Inputs.of("callerId", EMPLOYEE, "organizationId", ORG));
        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).contains("Oficina").contains("CONTINUOUS").contains("08:00");
    }

    @Test
    void aPersonOutsideTheOrganizationIsRejected() {
        assertThat(useCase.execute(Inputs.of("callerId", STRANGER, "organizationId", ORG)).status()).isEqualTo(403);
    }
}
