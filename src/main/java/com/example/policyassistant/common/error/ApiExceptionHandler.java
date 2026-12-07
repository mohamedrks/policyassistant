package com.example.policyassistant.common.error;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.policyassistant.client.service.ClientNotFoundException;

/** Provides safe, consistent problem responses for invalid API requests. */
@RestControllerAdvice
public class ApiExceptionHandler {

	/**
	 * Handles bean-validation failures without returning rejected values.
	 *
	 * @param exception the validation exception
	 * @return a bad-request problem detail with field-level messages
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "The request contains invalid values.");
		problem.setTitle("Validation failed");

		List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> Map.of(
						"field", error.getField(),
						"message", Objects.requireNonNullElse(error.getDefaultMessage(), "Invalid value.")))
				.toList();
		problem.setProperty("errors", errors);
		return problem;
	}

	/**
	 * Handles requests for clients that do not exist.
	 *
	 * @param exception the client-not-found exception
	 * @return a not-found problem detail
	 */
	@ExceptionHandler(ClientNotFoundException.class)
	public ProblemDetail handleClientNotFound(ClientNotFoundException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Client not found");
		return problem;
	}

	/**
	 * Handles unreadable request bodies without exposing parser internals.
	 *
	 * @param exception the unreadable-message exception
	 * @return a bad-request problem detail
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handleUnreadableRequest(HttpMessageNotReadableException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "The request body is invalid or malformed.");
		problem.setTitle("Malformed request");
		return problem;
	}

	/**
	 * Handles concurrent modifications detected by optimistic locking.
	 *
	 * @param exception the optimistic-locking exception
	 * @return a conflict problem detail
	 */
	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ProblemDetail handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT, "The resource was modified by another request. Retrieve it and try again.");
		problem.setTitle("Concurrent modification");
		return problem;
	}
}
