package com.microservice.songservice.controller;

import java.util.Map;

import com.microservice.songservice.dto.DeletedIdsResponse;
import com.microservice.songservice.dto.SongRequest;
import com.microservice.songservice.dto.SongResponse;
import com.microservice.songservice.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/songs")
public class SongController
{
	private final SongService songService;

	public SongController(SongService songService)
	{
		this.songService = songService;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Long>> create(@Valid @RequestBody SongRequest request)
	{
		return ResponseEntity.ok(Map.of("id", songService.create(request)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<SongResponse> get(@PathVariable String id)
	{
		return ResponseEntity.ok(songService.get(id));
	}

	@DeleteMapping
	public ResponseEntity<DeletedIdsResponse> delete(@RequestParam String id)
	{
		return ResponseEntity.ok(new DeletedIdsResponse(songService.delete(id)));
	}
}
