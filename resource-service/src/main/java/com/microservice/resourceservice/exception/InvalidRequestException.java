package com.microservice.resourceservice.exception;

public class InvalidRequestException extends RuntimeException
{
	public InvalidRequestException(String message)
	{
		super(message);
	}
}
