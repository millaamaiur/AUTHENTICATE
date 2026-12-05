package es.deusto.sd.user_interface.entity;

import java.util.List;

public record Employee(
		String id,
		String name,
		String surname,
		String nationalId,
		String authenticateId,
		List<Double> biometricVector,
		boolean active) {
}
