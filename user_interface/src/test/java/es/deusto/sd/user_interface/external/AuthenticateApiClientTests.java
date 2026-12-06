package es.deusto.sd.user_interface.external;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.entity.Employee;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AuthenticateApiClientTests {

	private static final LocalDate START = LocalDate.of(2026, 10, 5);
	private static final LocalDate END = LocalDate.of(2026, 10, 9);

	private final List<Employee> employees = List.of(
			new Employee("TRA001", "Ane", "Etxeberria", "11111111A", "TRA001", List.of(0.1), true),
			new Employee("TRA002", "Jon", "Garcia", "22222222B", "TRA002", List.of(0.2), true),
			new Employee("TRA003", "Mikel", "Ruiz", "33333333C", "TRA003", List.of(0.3), false));

	private InformeApiDTO informe() {
		FichajeApiDTO salida = new FichajeApiDTO("TRA001", "ED1", "PU1", LocalDateTime.parse("2026-10-05T17:00:00"),
				"SALIDA");
		FichajeApiDTO entrada = new FichajeApiDTO("TRA001", "ED1", "PU1", LocalDateTime.parse("2026-10-05T08:00:00"),
				"ENTRADA");
		return new InformeApiDTO(
				List.of("TRA002"),
				List.of("TRA003"),
				Map.of("TRA001", 2, "TRA002", 0),
				START, END,
				Map.of("TRA001", List.of(salida, entrada)));
	}

	@Test
	void translatesPeriodAndEmployeeLists() {
		AttendanceReport report = AuthenticateApiClient.toAttendanceReport(informe(), employees, START, END);

		assertEquals(START, report.startDate());
		assertEquals(END, report.endDate());
		assertEquals(List.of("TRA001", "TRA002"),
				report.activeEmployees().stream().map(Employee::authenticateId).toList());
		assertEquals(List.of("Mikel"), report.deactivatedEmployees().stream().map(Employee::name).toList());
	}

	@Test
	void summarisesOnlyEmployeesWithCorrectEntriesWithTheirNames() {
		AttendanceReport report = AuthenticateApiClient.toAttendanceReport(informe(), employees, START, END);

		assertEquals(1, report.employeesWithCorrectEntries().size());
		var summary = report.employeesWithCorrectEntries().get(0);
		assertEquals("TRA001", summary.employeeId());
		assertEquals("Ane", summary.name());
		assertEquals("Etxeberria", summary.surname());
		assertEquals(2, summary.clockInCount());
		assertEquals(2, summary.clockOutCount());
	}

	@Test
	void translatesHistoryOrderedByTimeWithReadableTypes() {
		AttendanceReport report = AuthenticateApiClient.toAttendanceReport(informe(), employees, START, END);

		assertEquals(1, report.clockHistory().size());
		var history = report.clockHistory().get(0);
		assertEquals("Ane", history.name());
		assertEquals("Clock in", history.entries().get(0).type());
		assertEquals("Clock out", history.entries().get(1).type());
		assertTrue(history.entries().get(0).timestamp().isBefore(history.entries().get(1).timestamp()));
	}

	@Test
	void usesTheIdWhenTheEmployeeIsNoLongerListed() {
		AttendanceReport report = AuthenticateApiClient.toAttendanceReport(informe(), List.of(), START, END);

		assertEquals("TRA001", report.employeesWithCorrectEntries().get(0).name());
	}
}
