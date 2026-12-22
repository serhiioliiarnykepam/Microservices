package com.microservice.resourceservice.dto;

import java.util.List;

public record DeletedIdsResponse(List<Long> ids) {
}
