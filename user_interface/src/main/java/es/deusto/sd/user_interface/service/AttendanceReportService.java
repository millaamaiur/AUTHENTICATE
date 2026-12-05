package es.deusto.sd.user_interface.service;

import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.external.IAuthenticateApiClient;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class AttendanceReportService {

	private final IAuthenticateApiClient apiClient;

	public AttendanceReportService(IAuthenticateApiClient apiClient) {
		this.apiClient = apiClient;
	}

	public AttendanceReport getReport(LocalDate startDate, LocalDate endDate) {
		if (startDate == null || endDate == null) {
			throw new IllegalArgumentException("Both report dates are required.");
		}
		if (endDate.isBefore(startDate)) {
			throw new IllegalArgumentException("The end date must be on or after the start date.");
		}
		return apiClient.getAttendanceReport(startDate, endDate);
	}
}
