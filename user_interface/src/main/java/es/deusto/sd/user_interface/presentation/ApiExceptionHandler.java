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
		return ResponseEntity.status(status).body(new ApiError("External service returned " + status.value() + "."));
	}

	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<ApiError> handleUpstreamConnection(ResourceAccessException exception) {
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
				.body(new ApiError("The external Authenticate service could not be reached."));
	}

	public record ApiError(String error) {
	}
}
