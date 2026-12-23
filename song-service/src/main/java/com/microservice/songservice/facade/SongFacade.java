package com.microservice.songservice.facade;

import java.util.List;
import java.util.Map;

import com.microservice.songservice.dto.DeletedIdsResponse;
import com.microservice.songservice.dto.SongRequest;
import com.microservice.songservice.dto.SongResponse;
import com.microservice.songservice.service.SongService;
import org.springframework.stereotype.Component;

@Component
public class SongFacade
{
	private final SongService songService;

	public SongFacade(SongService songService)
	{
		this.songService = songService;
	}

	public Map<String, Long> create(SongRequest request)
	{
		return Map.of("id", songService.create(request));
	}

	public SongResponse get(String id)
	{
		return songService.get(id);
	}

	public DeletedIdsResponse delete(String id)
	{
		List<Long> deletedIds = songService.delete(id);
		return new DeletedIdsResponse(deletedIds);
	}
}
