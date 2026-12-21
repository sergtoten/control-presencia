package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Schedule;

import java.util.List;
import java.util.Optional;

public interface ScheduleStore {

    boolean save(Schedule schedule, String createdBy);
    Optional<Schedule> findBy(String scheduleId);
    List<Schedule> schedulesOf(String organizationId);

}
