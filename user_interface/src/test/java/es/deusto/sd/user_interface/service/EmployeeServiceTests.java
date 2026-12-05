package es.deusto.sd.user_interface.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import es.deusto.sd.user_interface.entity.Employee;
import es.deusto.sd.user_interface.external.IAuthenticateApiClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTests {

	@Mock
	private IAuthenticateApiClient apiClient;

	@InjectMocks
	private EmployeeService employeeService;

	@Test
	void createsValidEmployeeThroughExternalApi() {
		Employee employee = new Employee(null, "Ada", "Lovelace", "N-123", "CT-123", List.of(0.1, -0.2), true);
		when(apiClient.createEmployee(employee)).thenReturn(employee);

		assertEquals(employee, employeeService.createEmployee(employee));

		verify(apiClient).createEmployee(employee);
	}

	@Test
	void rejectsMissingOrInvalidBiometricVectorBeforeExternalRequest() {
		Employee employee = new Employee(null, "Ada", "Lovelace", "N-123", "CT-123", List.of(Double.NaN), true);

		assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(employee));

		verifyNoInteractions(apiClient);
	}
}
