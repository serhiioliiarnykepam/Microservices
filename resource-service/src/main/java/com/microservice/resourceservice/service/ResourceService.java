package com.microservice.resourceservice.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.microservice.resourceservice.audio.Mp3Metadata;
import com.microservice.resourceservice.audio.Mp3MetadataExtractor;
import com.microservice.resourceservice.client.SongClient;
import com.microservice.resourceservice.client.SongMetadataRequest;
import com.microservice.resourceservice.exception.NotFoundException;
import com.microservice.resourceservice.model.Resource;
import com.microservice.resourceservice.repository.ResourceRepository;
import com.microservice.resourceservice.validation.ResourceIdParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResourceService
{
	private final ResourceRepository repository;

	private final Mp3MetadataExtractor metadataExtractor;

	private final SongClient songClient;

	public ResourceService(ResourceRepository repository, Mp3MetadataExtractor metadataExtractor, SongClient songClient)
	{
		this.repository = repository;
		this.metadataExtractor = metadataExtractor;
		this.songClient = songClient;
	}

	@Transactional
	public Long create(String contentType, byte[] content)
	{
		final Mp3Metadata metadata = metadataExtractor.extract(contentType, content);
		final long id = repository.saveAndFlush(new Resource(content))
								  .getId();

		songClient.create(createSongMetadataRequest(id, metadata));

		return id;
	}

	@Transactional(readOnly = true)
	public byte[] get(String rawId)
	{
		long id = ResourceIdParser.parse(rawId);
		return repository.findById(id)
						 .map(Resource::getContent)
						 .orElseThrow(() -> new NotFoundException("Resource with ID=" + id + " not found"));
	}

	@Transactional
	public List<Long> delete(String csvIds)
	{
		List<Long> ids = ResourceIdParser.parseCsv(csvIds);
		Set<Long> existingIds = repository.findAllById(ids)
										  .stream()
										  .map(Resource::getId)
										  .collect(Collectors.toSet());
		List<Long> deleted = ids.stream()
								.filter(existingIds::contains)
								.toList();
		if (!deleted.isEmpty())
		{
			repository.deleteAllById(deleted);
			songClient.delete(deleted);
		}
		return deleted;
	}

	private SongMetadataRequest createSongMetadataRequest(final long id, final Mp3Metadata metadata)
	{
		return new SongMetadataRequest(
				id, metadata.name(), metadata.artist(), metadata.album(), metadata.duration(), metadata.year());
	}
}
