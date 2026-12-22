package com.microservice.songservice.dto;

import java.util.List;

public record DeletedIdsResponse(List<Long> ids) {
}
