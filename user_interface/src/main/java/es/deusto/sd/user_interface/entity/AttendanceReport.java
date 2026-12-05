package es.deusto.sd.user_interface.entity;

import java.time.LocalDate;
import java.util.List;

public record AttendanceReport(
		LocalDate startDate,
		LocalDate endDate,
		List<Employee> activeEmployees,
		List<Employee> deactivatedEmployees,
		List<AttendanceSummary> employeesWithCorrectEntries,
		List<AttendanceHistory> clockHistory) {
}
