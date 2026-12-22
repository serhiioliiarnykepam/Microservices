package com.microservice.resourceservice.controller;

import java.util.Map;

import com.microservice.resourceservice.audio.Mp3MetadataExtractor;
import com.microservice.resourceservice.dto.DeletedIdsResponse;
import com.microservice.resourceservice.service.ResourceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resources")
public class ResourceController
{
	private final ResourceService resourceService;

	public ResourceController(ResourceService resourceService)
	{
		this.resourceService = resourceService;
	}

	@PostMapping
	public ResponseEntity<Map<String, Long>> create(
			@RequestHeader(value = HttpHeaders.CONTENT_TYPE) String contentType,
			@RequestBody byte[] content)
	{
		return ResponseEntity.ok(Map.of("id", resourceService.create(contentType, content)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<byte[]> get(@PathVariable String id)
	{
		return ResponseEntity.ok()
							 .contentType(MediaType.valueOf(Mp3MetadataExtractor.MP3_MEDIA_TYPE))
							 .body(resourceService.get(id));
	}

	@DeleteMapping
	public ResponseEntity<DeletedIdsResponse> delete(@RequestParam String id)
	{
		return ResponseEntity.ok(new DeletedIdsResponse(resourceService.delete(id)));
	}
}
