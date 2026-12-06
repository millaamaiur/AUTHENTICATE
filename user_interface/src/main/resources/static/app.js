const usersEndpoint = "/api/users";
const employeeForm = document.querySelector("#employee-form");
const employeeList = document.querySelector("#employee-list");
const usersMessage = document.querySelector("#users-message");
const reportMessage = document.querySelector("#report-message");
let employees = [];

async function request(url, options = {}) {
	const response = await fetch(url, {
		...options,
		headers: { "Content-Type": "application/json", ...options.headers }
	});
	if (!response.ok) {
		const body = await response.json().catch(() => null);
		throw new Error(body?.error || `Request failed (${response.status}).`);
	}
	if (response.status === 204) return null;
	return response.json();
}

function showMessage(element, message, isError = false) {
	element.textContent = message;
	element.classList.toggle("error", isError);
	element.classList.remove("hidden");
}

function hideMessage(element) {
	element.classList.add("hidden");
}

function appendText(parent, tag, className, value) {
	const element = document.createElement(tag);
	if (className) element.className = className;
	element.textContent = value ?? "";
	parent.append(element);
	return element;
}

function makeButton(label, title, action, isDanger = false) {
	const button = document.createElement("button");
	button.type = "button";
	button.className = `icon-button${isDanger ? " danger" : ""}`;
	button.textContent = label;
	button.title = title;
	button.setAttribute("aria-label", title);
	button.addEventListener("click", action);
	return button;
}

function renderEmployees() {
	employeeList.replaceChildren();
	document.querySelector("#employee-count").textContent = `${employees.length} ${employees.length === 1 ? "person" : "people"}`;
	document.querySelector("#empty-users").classList.toggle("hidden", employees.length > 0);

	for (const employee of employees) {
		const row = document.createElement("tr");
		const person = document.createElement("td");
		appendText(person, "div", "employee-name", `${employee.name} ${employee.surname}`);
		appendText(person, "div", "employee-sub", employee.id ? `Employee ${employee.id}` : "Employee");
		row.append(person);

		const identifiers = document.createElement("td");
		identifiers.className = "id-cell";
		appendText(identifiers, "div", "", employee.nationalId);
		appendText(identifiers, "span", "", `Authenticate · ${employee.authenticateId}`);
		row.append(identifiers);

		const status = document.createElement("td");
		appendText(status, "span", `badge ${employee.active ? "active" : "inactive"}`, employee.active ? "Active" : "Deactivated");
		row.append(status);

		const actions = document.createElement("td");
		const controls = document.createElement("div");
		controls.className = "row-actions";
		controls.append(makeButton("Edit", `Edit ${employee.name}`, () => editEmployee(employee)));
		controls.append(makeButton(employee.active ? "Disable" : "Activate",
			`${employee.active ? "Deactivate" : "Activate"} ${employee.name}`,
			() => changeStatus(employee, !employee.active)));
		controls.append(makeButton("Delete", `Delete ${employee.name}`, () => deleteEmployee(employee), true));
		actions.append(controls);
		row.append(actions);
		employeeList.append(row);
	}
}

async function loadEmployees() {
	hideMessage(usersMessage);
	try {
		employees = await request(usersEndpoint);
		renderEmployees();
	} catch (error) {
		showMessage(usersMessage, error.message, true);
	}
}

function readEmployeeForm() {
	const rawVector = document.querySelector("#biometric-vector").value.trim();
	const vector = rawVector.split(",").map(value => Number(value.trim()));
	if (!rawVector || vector.some(value => !Number.isFinite(value))) {
		throw new Error("Enter a comma-separated list of valid biometric numbers.");
	}
	return {
		name: document.querySelector("#name").value.trim(),
		surname: document.querySelector("#surname").value.trim(),
		nationalId: document.querySelector("#national-id").value.trim(),
		authenticateId: document.querySelector("#authenticate-id").value.trim(),
		biometricVector: vector
	};
}

employeeForm.addEventListener("submit", async event => {
	event.preventDefault();
	hideMessage(usersMessage);
	const id = document.querySelector("#employee-id").value;
	try {
		const employee = readEmployeeForm();
		if (id) {
			const current = employees.find(item => String(item.id) === id);
			await request(`${usersEndpoint}/${encodeURIComponent(id)}`, {
				method: "PUT",
				body: JSON.stringify({ ...current, ...employee })
			});
			showMessage(usersMessage, "Employee profile updated.");
		} else {
			await request(usersEndpoint, { method: "POST", body: JSON.stringify({ ...employee, active: true }) });
			showMessage(usersMessage, "Employee created and activated.");
		}
		resetForm();
		await loadEmployees();
	} catch (error) {
		showMessage(usersMessage, error.message, true);
	}
});

function editEmployee(employee) {
	document.querySelector("#employee-id").value = employee.id ?? "";
	document.querySelector("#name").value = employee.name ?? "";
	document.querySelector("#surname").value = employee.surname ?? "";
	document.querySelector("#national-id").value = employee.nationalId ?? "";
	document.querySelector("#authenticate-id").value = employee.authenticateId ?? "";
	document.querySelector("#authenticate-id").readOnly = true;
	document.querySelector("#biometric-vector").value = (employee.biometricVector ?? []).join(", ");
	document.querySelector("#form-title").textContent = "Edit employee";
	document.querySelector("#save-employee").textContent = "Save changes";
	document.querySelector("#cancel-edit").classList.remove("hidden");
	document.querySelector("#name").focus();
}

function resetForm() {
	employeeForm.reset();
	document.querySelector("#employee-id").value = "";
	document.querySelector("#authenticate-id").readOnly = false;
	document.querySelector("#form-title").textContent = "Add an employee";
	document.querySelector("#save-employee").textContent = "Create employee";
	document.querySelector("#cancel-edit").classList.add("hidden");
}

async function changeStatus(employee, activate) {
	hideMessage(usersMessage);
	try {
		const id = encodeURIComponent(employee.id);
		await request(`${usersEndpoint}/${id}/${activate ? "activate" : "deactivate"}`, { method: "POST" });
		showMessage(usersMessage, `Employee ${activate ? "activated" : "deactivated"}.`);
		await loadEmployees();
	} catch (error) {
		showMessage(usersMessage, error.message, true);
	}
}

async function deleteEmployee(employee) {
	if (!window.confirm(`Permanently delete ${employee.name} ${employee.surname}? This is different from deactivating an account.`)) return;
	hideMessage(usersMessage);
	try {
		await request(`${usersEndpoint}/${encodeURIComponent(employee.id)}`, { method: "DELETE" });
		showMessage(usersMessage, "Employee permanently deleted.");
		await loadEmployees();
	} catch (error) {
		showMessage(usersMessage, error.message, true);
	}
}

document.querySelector("#cancel-edit").addEventListener("click", resetForm);
document.querySelector("#refresh-users").addEventListener("click", loadEmployees);

document.querySelectorAll(".tab").forEach(tab => {
	tab.addEventListener("click", () => {
		document.querySelectorAll(".tab").forEach(item => {
			const selected = item === tab;
			item.classList.toggle("active", selected);
			item.setAttribute("aria-selected", String(selected));
		});
		document.querySelectorAll(".panel").forEach(panel => panel.classList.toggle("hidden", panel.id !== tab.dataset.panel));
	});
});

function renderEmployeeNames(target, list, statusSuffix = "") {
	target.replaceChildren();
	if (!list?.length) {
		appendText(target, "div", "empty-inline", "No employees in this category.");
		return;
	}
	for (const employee of list) {
		const item = document.createElement("div");
		item.className = "report-person";
		appendText(item, "span", "", `${employee.name} ${employee.surname}`);
		const detail = employee.employeeId
			? `${employee.clockInCount ?? 0} in · ${employee.clockOutCount ?? 0} out`
			: statusSuffix;
		appendText(item, "small", "", detail);
		target.append(item);
	}
}

function renderHistory(histories) {
	const target = document.querySelector("#history-list");
	target.replaceChildren();
	const entries = (histories ?? []).flatMap(history =>
		(history.entries ?? []).map(entry => ({ ...entry, name: history.name, surname: history.surname }))
	).sort((left, right) => String(right.timestamp).localeCompare(String(left.timestamp)));
	document.querySelector("#empty-history").classList.toggle("hidden", entries.length > 0);
	for (const entry of entries) {
		const row = document.createElement("div");
		row.className = "history-row";
		appendText(row, "span", "history-person", `${entry.name} ${entry.surname}`);
		const kind = appendText(row, "span", "history-kind", entry.type);
		if (String(entry.type).toLowerCase().includes("out")) kind.classList.add("clock-out");
		const time = new Date(entry.timestamp);
		appendText(row, "time", "history-time", Number.isNaN(time.getTime()) ? entry.timestamp : time.toLocaleString());
		target.append(row);
	}
}

document.querySelector("#report-form").addEventListener("submit", async event => {
	event.preventDefault();
	hideMessage(reportMessage);
	const startDate = document.querySelector("#start-date").value;
	const endDate = document.querySelector("#end-date").value;
	if (endDate < startDate) {
		showMessage(reportMessage, "The end date must be on or after the start date.", true);
		return;
	}
	try {
		const query = new URLSearchParams({ startDate, endDate });
		const report = await request(`/api/reports/attendance?${query}`);
		document.querySelector("#report-period-label").textContent = `${report.startDate} through ${report.endDate}`;
		renderEmployeeNames(document.querySelector("#active-employees"), report.activeEmployees, "Active");
		renderEmployeeNames(document.querySelector("#deactivated-employees"), report.deactivatedEmployees, "Deactivated");
		renderEmployeeNames(document.querySelector("#correct-employees"), report.employeesWithCorrectEntries);
		document.querySelector("#active-count").textContent = report.activeEmployees?.length ?? 0;
		document.querySelector("#deactivated-count").textContent = report.deactivatedEmployees?.length ?? 0;
		document.querySelector("#correct-count").textContent = report.employeesWithCorrectEntries?.length ?? 0;
		renderHistory(report.clockHistory);
		document.querySelector("#report-results").classList.remove("hidden");
	} catch (error) {
		document.querySelector("#report-results").classList.add("hidden");
		showMessage(reportMessage, error.message, true);
	}
});

document.querySelector("#start-date").value = new Date().toISOString().slice(0, 10);
document.querySelector("#end-date").value = new Date().toISOString().slice(0, 10);
loadEmployees();
