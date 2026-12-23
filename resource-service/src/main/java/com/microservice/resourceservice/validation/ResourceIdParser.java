package com.microservice.resourceservice.validation;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class ResourceIdParser {
    private static final int MAX_CSV_LENGTH = 200;
    private static final Pattern DIGITS = Pattern.compile("[0-9]+");

    private ResourceIdParser() {
    }

    public static List<Long> parseCsv(String csv) {
        if (csv != null && csv.length() > MAX_CSV_LENGTH) {
            throw new InvalidRequestException("CSV string is too long: received " + csv.length()
                    + " characters, maximum allowed is " + MAX_CSV_LENGTH);
        }
        if (csv == null || csv.isBlank()) {
            throw new InvalidRequestException("ID list must be a non-empty comma-separated list no longer than 200 characters");
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (String value : csv.split(",", -1)) {
            String id = value.trim();
            ids.add(parse(id, "Invalid ID format: '" + id + "'. Only positive integers are allowed"));
        }
        return List.copyOf(ids);
    }

    public static long parse(String value) {
        return parse(value, "Invalid value '" + value + "' for ID. Must be a positive integer");
    }

    private static long parse(String value, String errorMessage) {
        if (value == null || !DIGITS.matcher(value).matches()) {
            throw new InvalidRequestException(errorMessage);
        }
        try {
            long id = Long.parseLong(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException exception) {
            throw new InvalidRequestException(errorMessage);
        }
        throw new InvalidRequestException(errorMessage);
    }
}
