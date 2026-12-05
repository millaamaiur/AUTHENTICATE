package es.deusto.sd.user_interface.entity;

import java.util.List;

public record AttendanceHistory(
		String employeeId,
		String name,
		String surname,
		List<AttendanceEntry> entries) {
}
