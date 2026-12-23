package com.microservice.resourceservice.audio;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

import com.microservice.resourceservice.exception.InvalidMp3Exception;
import com.microservice.resourceservice.exception.InvalidRequestException;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

@Component
public class Mp3MetadataExtractor
{
	public static final String MP3_MEDIA_TYPE = "audio/mpeg";

	private static final Tika TIKA = new Tika();

	private static final MediaType MP3 = MediaType.parseMediaType(MP3_MEDIA_TYPE);

	public Mp3Metadata extract(String contentType, byte[] content)
	{
		if (!isMp3ContentType(contentType))
		{
			throw new InvalidRequestException("Invalid file format: " + contentType + ". Only MP3 files are allowed");
		}
		if (content == null || content.length == 0 || !MP3_MEDIA_TYPE.equals(TIKA.detect(content)))
		{
			throw new InvalidMp3Exception("Invalid MP3 file");
		}

		Metadata metadata = new Metadata();
		try
		{
			new AutoDetectParser().parse(new ByteArrayInputStream(content), new DefaultHandler(), metadata,
										 new ParseContext());
		}
		catch (IOException | SAXException | TikaException exception)
		{
			throw new InvalidMp3Exception("Invalid MP3 file", exception);
		}

		String year = metadata.get(XMPDM.RELEASE_DATE);
		return new Mp3Metadata(
				metadata.get(TikaCoreProperties.TITLE),
				metadata.get(XMPDM.ARTIST),
				metadata.get(XMPDM.ALBUM),
				formatDuration(metadata.get(XMPDM.DURATION)),
				year == null ? metadata.get(TikaCoreProperties.CREATED) : year);
	}

	private static boolean isMp3ContentType(String contentType)
	{
		if (contentType == null)
		{
			return false;
		}
		try
		{
			return MP3.equalsTypeAndSubtype(MediaType.parseMediaType(contentType));
		}
		catch (InvalidMediaTypeException exception)
		{
			return false;
		}
	}

	private static String formatDuration(String durationInSeconds)
	{
		if (durationInSeconds == null || durationInSeconds.isBlank())
		{
			return null;
		}
		try
		{
			long seconds = (long) Math.floor(Double.parseDouble(durationInSeconds));
			return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
		}
		catch (NumberFormatException exception)
		{
			throw new InvalidMp3Exception("MP3 duration metadata is invalid", exception);
		}
	}
}
