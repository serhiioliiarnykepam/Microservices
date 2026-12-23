package com.microservice.resourceservice.facade;

import java.util.List;
import java.util.Map;

import com.microservice.resourceservice.dto.DeletedIdsResponse;
import com.microservice.resourceservice.service.ResourceService;
import org.springframework.stereotype.Component;

@Component
public class ResourceFacade
{
	private final ResourceService resourceService;

	public ResourceFacade(ResourceService resourceService)
	{
		this.resourceService = resourceService;
	}

	public Map<String, Long> create(String contentType, byte[] content)
	{
		return Map.of("id", resourceService.create(contentType, content));
	}

	public byte[] get(String id)
	{
		return resourceService.get(id);
	}

	public DeletedIdsResponse delete(String id)
	{
		List<Long> deletedIds = resourceService.delete(id);
		return new DeletedIdsResponse(deletedIds);
	}
}
