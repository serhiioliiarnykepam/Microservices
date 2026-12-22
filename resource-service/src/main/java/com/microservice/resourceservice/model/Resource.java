package com.microservice.resourceservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "resources")
public class Resource
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, columnDefinition = "bytea")
	private byte[] content;

	protected Resource()
	{
	}

	public Resource(byte[] content)
	{
		this.content = content;
	}

	public Long getId()
	{
		return id;
	}

	public byte[] getContent()
	{
		return content;
	}
}
