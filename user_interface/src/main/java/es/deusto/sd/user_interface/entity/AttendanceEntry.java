package es.deusto.sd.user_interface.entity;

import java.time.LocalDateTime;

public record AttendanceEntry(String type, LocalDateTime timestamp) {
}
