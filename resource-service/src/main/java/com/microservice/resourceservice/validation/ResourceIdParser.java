package com.microservice.resourceservice.validation;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class ResourceIdParser {
    private static final int MAX_CSV_LENGTH = 200;
    private static final Pattern DIGITS = Pattern.compile("[0-9]+");
    private static final String INVALID_ID = "ID must be a positive integer";

    private ResourceIdParser() {
    }

    public static List<Long> parseCsv(String csv) {
        if (csv == null || csv.isBlank() || csv.length() > MAX_CSV_LENGTH) {
            throw new InvalidRequestException("ID list must be a non-empty comma-separated list no longer than 200 characters");
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (String value : csv.split(",", -1)) {
            ids.add(parse(value.trim()));
        }
        return List.copyOf(ids);
    }

    public static long parse(String value) {
        if (value == null || !DIGITS.matcher(value).matches()) {
            throw new InvalidRequestException(INVALID_ID);
        }
        try {
            long id = Long.parseLong(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException exception) {
            throw new InvalidRequestException(INVALID_ID);
        }
        throw new InvalidRequestException(INVALID_ID);
    }
}
