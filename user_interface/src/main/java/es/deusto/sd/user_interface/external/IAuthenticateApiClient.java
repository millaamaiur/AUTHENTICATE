package es.deusto.sd.user_interface.external;

import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.entity.Employee;
import java.time.LocalDate;
import java.util.List;

public interface IAuthenticateApiClient {

	List<Employee> getEmployees();

	Employee createEmployee(Employee employee);

	Employee updateEmployee(String id, Employee employee);

	Employee activateEmployee(String id);

	Employee deactivateEmployee(String id);

	void deleteEmployee(String id);

	AttendanceReport getAttendanceReport(LocalDate startDate, LocalDate endDate);
}
