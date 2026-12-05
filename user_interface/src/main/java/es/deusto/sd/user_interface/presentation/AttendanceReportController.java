package es.deusto.sd.user_interface.presentation;

import es.deusto.sd.user_interface.entity.AttendanceReport;
import es.deusto.sd.user_interface.service.AttendanceReportService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class AttendanceReportController {

	private final AttendanceReportService reportService;

	public AttendanceReportController(AttendanceReportService reportService) {
		this.reportService = reportService;
	}

	@GetMapping("/attendance")
	public AttendanceReport getAttendanceReport(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
		return reportService.getReport(startDate, endDate);
	}
}
