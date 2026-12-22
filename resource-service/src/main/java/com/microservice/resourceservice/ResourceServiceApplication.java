package com.microservice.resourceservice;

import com.microservice.resourceservice.client.SongClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(clients = SongClient.class)
public class ResourceServiceApplication
{

	public static void main(String[] args)
	{
		SpringApplication.run(ResourceServiceApplication.class, args);
	}

}
