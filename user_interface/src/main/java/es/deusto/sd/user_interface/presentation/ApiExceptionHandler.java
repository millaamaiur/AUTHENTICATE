package es.deusto.sd.user_interface.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiError> handleInvalidRequest(IllegalArgumentException exception) {
		return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
	}

	@ExceptionHandler(RestClientResponseException.class)
	public ResponseEntity<ApiError> handleUpstreamResponse(RestClientResponseException exception) {
		HttpStatusCode status = exception.getStatusCode();
		String message = switch (status.value()) {
			case 400 -> "The biometric vector is not valid.";
			case 404 -> "The employee does not exist.";
			case 409 -> "An employee with that Authenticate ID already exists.";
			default -> "The external service returned an error (" + status.value() + ").";
		};
		return ResponseEntity.status(status).body(new ApiError(message));
	}

	@ExceptionHandler(UnsupportedOperationException.class)
	public ResponseEntity<ApiError> handleUnsupported(UnsupportedOperationException exception) {
		return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(new ApiError(exception.getMessage()));
	}

	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<ApiError> handleUpstreamConnection(ResourceAccessException exception) {
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
				.body(new ApiError("The external Authenticate service could not be reached."));
	}

	public record ApiError(String error) {
	}
}
