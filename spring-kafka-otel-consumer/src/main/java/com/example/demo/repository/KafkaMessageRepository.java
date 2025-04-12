package com.example.demo.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.example.demo.data.entities.KafkaMessageEntity;

public interface KafkaMessageRepository extends CrudRepository<KafkaMessageEntity, UUID> {
	// Additional custom queries if needed
}