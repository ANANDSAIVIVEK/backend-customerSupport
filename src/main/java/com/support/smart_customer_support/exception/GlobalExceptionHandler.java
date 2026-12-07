package com.support.smart_customer_support.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import com.support.smart_customer_support.dto.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String message, WebRequest request) {
		String path = ((ServletWebRequest) request).getRequest().getRequestURI();
		ApiErrorResponse response = new ApiErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
				message, path);
		return ResponseEntity.status(status).body(response);

	}

	// 404 - Resource not found
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}

	// 400 - Invalid request
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ApiErrorResponse> handleBadRequest(BadRequestException ex, WebRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
	}

	// 403 - User is authenticated but not allowed
	@ExceptionHandler({ ForbiddenException.class, AccessDeniedException.class })
	public ResponseEntity<ApiErrorResponse> handleForbidden(RuntimeException ex, WebRequest request) {

		return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request);
	}

	// 400 - Invalid JSON or enum value
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidJson(HttpMessageNotReadableException ex, WebRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid request body or JSON value", request);
	}

	// 400 - Missing request parameter
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex,
			WebRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, ex.getParameterName() + " is required", request);
	}

	// 400 - Bean validation errors
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {

		FieldError fieldError = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);

		String message = fieldError != null ? fieldError.getField() + ": " + fieldError.getDefaultMessage()
				: "Request validation failed";

		return buildResponse(HttpStatus.BAD_REQUEST, message, request);
	}

	// 500 - Unexpected server error
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleGeneralException(Exception ex, WebRequest request) {

		// Log the actual exception on the server.
		ex.printStackTrace();

		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred", request);
	}

}
