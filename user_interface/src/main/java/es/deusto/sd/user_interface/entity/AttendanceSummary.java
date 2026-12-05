package es.deusto.sd.user_interface.entity;

public record AttendanceSummary(
		String employeeId,
		String name,
		String surname,
		int clockInCount,
		int clockOutCount) {
}
