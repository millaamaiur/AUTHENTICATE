package es.deusto.sd.user_interface.service;

import es.deusto.sd.user_interface.entity.Employee;
import es.deusto.sd.user_interface.external.IAuthenticateApiClient;
import es.deusto.sd.user_interface.external.UsuarioApiDTO;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

	private final IAuthenticateApiClient apiClient;

	public EmployeeService(IAuthenticateApiClient apiClient) {
		this.apiClient = apiClient;
	}

	public List<Employee> getEmployees() {
		return apiClient.getEmployees();
	}

	public Employee createEmployee(Employee employee) {
		validateEmployee(employee);
		return apiClient.createEmployee(employee);
	}

	public Employee updateEmployee(String id, Employee employee) {
		requireId(id);
		validateEmployee(employee);
		return apiClient.updateEmployee(id, employee);
	}

	public Employee activateEmployee(String id) {
		return apiClient.activateEmployee(requireId(id));
	}

	public Employee deactivateEmployee(String id) {
		return apiClient.deactivateEmployee(requireId(id));
	}

	public void deleteEmployee(String id) {
		apiClient.deleteEmployee(requireId(id));
	}

	private static void validateEmployee(Employee employee) {
		if (employee == null
				|| isBlank(employee.name())
				|| isBlank(employee.surname())
				|| isBlank(employee.nationalId())
				|| isBlank(employee.authenticateId())
				|| employee.biometricVector() == null
				|| employee.biometricVector().isEmpty()
				|| employee.biometricVector().stream().anyMatch(value -> value == null || !Double.isFinite(value))) {
			throw new IllegalArgumentException(
					"Name, surname, national ID, Authenticate ID and a valid biometric vector are required.");
		}
	}

	private static String requireId(String id) {
		if (isBlank(id)) {
			throw new IllegalArgumentException("Employee ID is required.");
		}
		return id;
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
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
