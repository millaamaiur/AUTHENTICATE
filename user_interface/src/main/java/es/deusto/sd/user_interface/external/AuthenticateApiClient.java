package es.deusto.sd.user_interface.external;

import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.entity.Employee;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AuthenticateApiClient implements IAuthenticateApiClient {

	private final RestClient restClient;

	public AuthenticateApiClient(@Value("${authenticate.api.base-url}") String baseUrl) {
		this.restClient = RestClient.create(baseUrl);
	}

	@Override
	public List<Employee> getEmployees() {
		return restClient.get()
				.uri("/usuarios")
				.retrieve()
				.body(new ParameterizedTypeReference<>() {
				});
	}

	@Override
	public Employee createEmployee(Employee employee) {
		return restClient.post()
				.uri("/usuarios")
				.body(employee)
				.retrieve()
				.body(Employee.class);
	}

	@Override
	public Employee updateEmployee(String id, Employee employee) {
		return restClient.put()
				.uri("/usuarios/{id}", id)
				.body(employee)
				.retrieve()
				.body(Employee.class);
	}

	@Override
	public Employee activateEmployee(String id) {
		return restClient.post()
				.uri("/usuarios/{id}/alta", id)
				.retrieve()
				.body(Employee.class);
	}

	@Override
	public Employee deactivateEmployee(String id) {
		return restClient.put()
				.uri("/usuarios/{id}/baja", id)
				.retrieve()
				.body(Employee.class);
	}

	@Override
	public void deleteEmployee(String id) {
		restClient.delete()
				.uri("/usuarios/{id}", id)
				.retrieve()
				.toBodilessEntity();
	}

	@Override
	public AttendanceReport getAttendanceReport(LocalDate startDate, LocalDate endDate) {
		return restClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/informes")
						.queryParam("inicio", startDate)
						.queryParam("fin", endDate)
						.build())
				.retrieve()
				.body(AttendanceReport.class);
	}
}
