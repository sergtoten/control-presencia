package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.DayReport;

public record DayReportView(String personId, String date, String status, long expectedMinutes,
                            long workedMinutes, long delayMinutes, long earlyDepartureMinutes) {

    public static DayReportView of(DayReport report) {
        return new DayReportView(report.personId(), report.date().toString(), report.status().name(),
                report.expectedHours().toMinutes(), report.workingHours().toMinutes(),
                report.retardation().toMinutes(), report.earlyDeparture().toMinutes());
    }
}
