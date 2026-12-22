package com.microservice.resourceservice.repository;

import com.microservice.resourceservice.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
}
