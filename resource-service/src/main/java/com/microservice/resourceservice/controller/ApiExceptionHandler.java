package com.microservice.resourceservice.controller;

import java.util.Map;

import com.microservice.resourceservice.audio.InvalidMp3Exception;
import com.microservice.resourceservice.dto.ErrorResponse;
import com.microservice.resourceservice.service.NotFoundException;
import com.microservice.resourceservice.validation.InvalidRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler
{
	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException exception)
	{
		return error(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(InvalidMp3Exception.class)
	public ResponseEntity<ErrorResponse> handleInvalidMp3(InvalidMp3Exception exception)
	{
		return ResponseEntity.badRequest()
							 .body(ErrorResponse.validation(
									 Map.of("file", "The request body must contain a valid MP3 file")));
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException exception)
	{
		return error(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
			HttpMessageNotReadableException.class})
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
