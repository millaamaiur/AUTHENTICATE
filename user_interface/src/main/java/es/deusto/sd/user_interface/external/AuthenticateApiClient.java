package es.deusto.sd.user_interface.external;

import es.deusto.sd.user_interface.entity.AttendanceEntry;
import es.deusto.sd.user_interface.entity.AttendanceHistory;
import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.entity.AttendanceSummary;
import es.deusto.sd.user_interface.entity.Employee;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

	private Employee getEmployee(String id) {
		UsuarioApiDTO usuario = restClient.get()
				.uri("/usuarios/{id}", id)
				.retrieve()
				.body(UsuarioApiDTO.class);
		return toEmployee(usuario);
	}

	@Override
	public Employee createEmployee(Employee employee) {
		restClient.post() // paso 4: método POST
				.uri("/usuarios") // a /usuarios
				.body(toApiDto(employee)) // paso 3: cuerpo ya traducido
				.retrieve() // enviar
				.toBodilessEntity(); // paso 5: no espero cuerpo
		return getEmployee(employee.authenticateId()); // pasos 6 y 7
	}

	@Override
	public Employee updateEmployee(String id, Employee employee) {
		restClient.put()
				.uri("/usuarios/{id}", id)
				.body(toApiDto(employee))
				.retrieve()
				.toBodilessEntity();
		return getEmployee(id);
	}

	@Override
	public Employee activateEmployee(String id) {
		// No implementado: reactivar a un usuario dado de baja no es compatible con la ApiRest de la app
		// de escritorio. Su alta (POST /usuarios) rechaza con 409 un idTrabajador que ya existe, aunque esté
		// de baja, y no hay otra operación para reactivarlo.
		throw new UnsupportedOperationException(
				"Reactivating an employee is not compatible with the desktop app REST API.");
	}

	@Override
	public Employee deactivateEmployee(String id) {
		restClient.put()
				.uri("/usuarios/{id}/baja", id)
				.retrieve()
				.toBodilessEntity();

		return getEmployee(id);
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
		InformeApiDTO informe = restClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/informes")
						.queryParam("inicio", startDate)
						.queryParam("fin", endDate)
						.build())
				.retrieve()
				.body(InformeApiDTO.class);
		// El informe solo trae identificadores: los nombres se obtienen de /usuarios.
		return toAttendanceReport(informe, getEmployees(), startDate, endDate);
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

	static AttendanceReport toAttendanceReport(InformeApiDTO informe, List<Employee> employees,
			LocalDate startDate, LocalDate endDate) {
		Map<String, Employee> byId = new HashMap<>();
		for (Employee employee : employees) {
			byId.put(employee.authenticateId(), employee);
		}

		Map<String, Integer> correctos = informe.getFichajesCorrectosPorTrabajador() == null
				? Map.of()
				: informe.getFichajesCorrectosPorTrabajador();
		Map<String, List<FichajeApiDTO>> historial = informe.getFichajesPorTrabajador() == null
				? Map.of()
				: informe.getFichajesPorTrabajador();
		List<String> bajas = informe.getBajas() == null ? List.of() : informe.getBajas();

		// Activos: los trabajadores activos que devuelve el informe.
		List<Employee> active = correctos.keySet().stream()
				.sorted()
				.map(id -> employeeOrPlaceholder(byId, id))
				.toList();

		// Dados de baja dentro del periodo.
		List<Employee> deactivated = bajas.stream()
				.sorted()
				.map(id -> employeeOrPlaceholder(byId, id))
				.toList();

		// Con fichajes correctos: cada día correcto aporta una entrada y una salida.
		List<AttendanceSummary> withCorrectEntries = correctos.entrySet().stream()
				.filter(entry -> entry.getValue() != null && entry.getValue() > 0)
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> {
					Employee employee = employeeOrPlaceholder(byId, entry.getKey());
					return new AttendanceSummary(entry.getKey(), employee.name(), employee.surname(),
							entry.getValue(), entry.getValue());
				})
				.toList();

		List<AttendanceHistory> clockHistory = historial.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> {
					Employee employee = employeeOrPlaceholder(byId, entry.getKey());
					List<AttendanceEntry> entries = entry.getValue().stream()
							.sorted(Comparator.comparing(FichajeApiDTO::getTimestamp))
							.map(f -> new AttendanceEntry(toClockType(f.getTipo()), f.getTimestamp()))
							.toList();
					return new AttendanceHistory(entry.getKey(), employee.name(), employee.surname(), entries);
				})
				.toList();

		return new AttendanceReport(
				informe.getFechaInicio() != null ? informe.getFechaInicio() : startDate,
				informe.getFechaFin() != null ? informe.getFechaFin() : endDate,
				active, deactivated, withCorrectEntries, clockHistory);
	}

	private static Employee employeeOrPlaceholder(Map<String, Employee> byId, String id) {
		Employee employee = byId.get(id);
		return employee != null ? employee : new Employee(id, id, "", "", id, List.of(), false);
	}

	private static String toClockType(String tipo) {
		if ("SALIDA".equalsIgnoreCase(tipo)) {
			return "Clock out";
		}
		if ("ENTRADA".equalsIgnoreCase(tipo)) {
			return "Clock in";
		}
		return tipo == null ? "" : tipo;
	}
}
