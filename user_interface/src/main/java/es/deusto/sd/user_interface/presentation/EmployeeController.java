package es.deusto.sd.user_interface.presentation;

import es.deusto.sd.user_interface.entity.Employee;
import es.deusto.sd.user_interface.service.EmployeeService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class EmployeeController {

	private final EmployeeService employeeService;

	public EmployeeController(EmployeeService employeeService) {
		this.employeeService = employeeService;
	}

	@GetMapping
	public List<Employee> getEmployees() {
		return employeeService.getEmployees();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Employee createEmployee(@RequestBody Employee employee) {
		return employeeService.createEmployee(employee);
	}

	@PutMapping("/{id}")
	public Employee updateEmployee(@PathVariable("id") String id, @RequestBody Employee employee) {
		return employeeService.updateEmployee(id, employee);
	}

	@PostMapping("/{id}/activate")
	public Employee activateEmployee(@PathVariable("id") String id) {
		return employeeService.activateEmployee(id);
	}

	@PostMapping("/{id}/deactivate")
	public Employee deactivateEmployee(@PathVariable("id") String id) {
		return employeeService.deactivateEmployee(id);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteEmployee(@PathVariable("id") String id) {
		employeeService.deleteEmployee(id);
	}
}
