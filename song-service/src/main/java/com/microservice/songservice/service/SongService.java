package com.microservice.songservice.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.microservice.songservice.dto.SongRequest;
import com.microservice.songservice.dto.SongResponse;
import com.microservice.songservice.exception.ConflictException;
import com.microservice.songservice.exception.NotFoundException;
import com.microservice.songservice.model.Song;
import com.microservice.songservice.repository.SongRepository;
import com.microservice.songservice.validation.SongIdParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SongService
{
	private final SongRepository repository;

	public SongService(SongRepository repository)
	{
		this.repository = repository;
	}

	@Transactional
	public Long create(SongRequest request)
	{
		if (repository.existsById(request.id()))
		{
			throw new ConflictException("Metadata for resource ID=" + request.id() + " already exists");
		}

		Song song = createSong(request);

		return repository.saveAndFlush(song)
						 .getId();
	}

	@Transactional(readOnly = true)
	public SongResponse get(String rawId)
	{
		long id = SongIdParser.parse(rawId);

		return repository.findById(id)
						 .map(SongService::toResponse)
						 .orElseThrow(() -> new NotFoundException("Song metadata for ID=" + id + " not found"));
	}

	@Transactional
	public List<Long> delete(String csvIds)
	{
		List<Long> ids = SongIdParser.parseCsv(csvIds);
		Set<Long> existingIds = repository.findAllById(ids)
										  .stream()
										  .map(Song::getId)
										  .collect(Collectors.toSet());
		List<Long> deleted = ids.stream()
								.filter(existingIds::contains)
								.toList();
		if (!deleted.isEmpty())
		{
			repository.deleteAllById(deleted);
		}
		return deleted;
	}

	private static Song createSong(final SongRequest request)
	{
		return new Song(request.id(), request.name(), request.artist(), request.album(),
						request.duration(), request.year());
	}

	private static SongResponse toResponse(Song song)
	{
		return new SongResponse(song.getId(), song.getName(), song.getArtist(), song.getAlbum(),
								song.getDuration(), song.getYear());
	}
}
