package es.deusto.sd.user_interface.external;

import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.entity.Employee;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
		List<UsuarioApiDTO> usuarios = restClient.get()
				.uri("/usuarios")
				.retrieve()
				.body(new ParameterizedTypeReference<List<UsuarioApiDTO>>() {
				});
		return usuarios.stream().map(this::toEmployee).toList();
	}
 
	public Employee getEmployee(String id){
		UsuarioApiDTO usuario = restClient.get()
				.uri("usuarios/{id}", id)
				.retrieve()
				.body(UsuarioApiDTO.class);
		return toEmployee(usuario);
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

	private UsuarioApiDTO toApiDto(Employee employee) {
        String vectorTexto = employee.biometricVector() == null ? null
                : employee.biometricVector().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));

        return new UsuarioApiDTO(
                employee.name(),
                employee.surname(),
                employee.nationalId(),
                employee.authenticateId(),
                vectorTexto,
                null, null, null);
    }

	private Employee toEmployee(UsuarioApiDTO dto) {
		String texto = dto.getVectorBiometrico();
		List<Double> vector = (texto == null || texto.isBlank())
				? List.of()
				: Arrays.stream(texto.split(","))
						.map(String::trim)
						.map(Double::parseDouble)
						.toList();
		return new Employee(
				dto.getIdTrabajador(), // id
				dto.getNombre(), // name
				dto.getApellidos(), // surname
				dto.getDni(), // nationalId
				dto.getIdTrabajador(), // authenticateId
				vector,
				Boolean.TRUE.equals(dto.getEstado())); // active
	}
}
