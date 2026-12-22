package com.microservice.songservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(String errorMessage, Map<String, String> details, String errorCode) {
    public static ErrorResponse simple(String message, int status) {
        return new ErrorResponse(message, null, Integer.toString(status));
    }

    public static ErrorResponse validation(Map<String, String> details) {
        return new ErrorResponse("Validation error", details, "400");
    }
}
