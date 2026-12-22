package com.microservice.resourceservice.client;

import java.util.List;
import org.springframework.cloud.openfeign.CollectionFormat;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "song-service", url = "${song-service.url}", path = "/songs")
public interface SongClient {
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    void create(@RequestBody SongMetadataRequest request);

    @DeleteMapping
    @CollectionFormat(feign.CollectionFormat.CSV)
    void delete(@RequestParam("id") List<Long> ids);
}
