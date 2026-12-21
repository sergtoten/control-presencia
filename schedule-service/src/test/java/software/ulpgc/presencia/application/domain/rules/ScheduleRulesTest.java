package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.ScheduleType;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleRulesTest {

    @Test
    void picksTheRuleOfEachType() {
        assertThat(ScheduleRules.of(ScheduleType.CONTINUOUS)).isInstanceOf(ContinuousRule.class);
        assertThat(ScheduleRules.of(ScheduleType.SPLIT)).isInstanceOf(SplitRule.class);
        assertThat(ScheduleRules.of(ScheduleType.SHIFTS)).isInstanceOf(ShiftRule.class);
        assertThat(ScheduleRules.of(ScheduleType.ON_CALL)).isInstanceOf(OnCallRule.class);
    }
}
