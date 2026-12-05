package es.deusto.sd.user_interface.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

import es.deusto.sd.user_interface.external.IAuthenticateApiClient;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AttendanceReportServiceTests {

	@Mock
	private IAuthenticateApiClient apiClient;

	@InjectMocks
	private AttendanceReportService reportService;

	@Test
	void rejectsReportPeriodWithEndBeforeStart() {
		assertThrows(IllegalArgumentException.class, () -> reportService.getReport(
				LocalDate.of(2026, 11, 30),
				LocalDate.of(2026, 11, 29)));

		verifyNoInteractions(apiClient);
	}
}
