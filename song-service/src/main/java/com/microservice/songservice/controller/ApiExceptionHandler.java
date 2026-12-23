package com.microservice.songservice.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.microservice.songservice.dto.ErrorResponse;
import com.microservice.songservice.service.ConflictException;
import com.microservice.songservice.service.NotFoundException;
import com.microservice.songservice.validation.InvalidRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler
{
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception)
	{
		Map<String, String> details = new LinkedHashMap<>();
		exception.getBindingResult()
				 .getFieldErrors()
				 .forEach(error ->
								  details.putIfAbsent(error.getField(), error.getDefaultMessage()));
		return ResponseEntity.badRequest()
							 .body(ErrorResponse.validation(details));
	}

	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException exception)
	{
		return error(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException exception)
	{
		return error(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ErrorResponse> handleConflict(ConflictException exception)
	{
		return error(HttpStatus.CONFLICT, exception.getMessage());
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException exception)
	{
		return error(HttpStatus.BAD_REQUEST, "Invalid content type: " + exception.getContentType()
				+ ". Only application/json is allowed");
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class})
	public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception exception)
	{
		return error(HttpStatus.BAD_REQUEST, "Request contains invalid or malformed values");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception)
	{
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred");
	}

	private ResponseEntity<ErrorResponse> error(HttpStatus status, String message)
	{
		return ResponseEntity.status(status)
							 .body(ErrorResponse.simple(message, status.value()));
	}
}
