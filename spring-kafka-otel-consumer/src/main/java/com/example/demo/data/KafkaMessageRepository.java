package com.example.demo.data;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

public interface KafkaMessageRepository extends CrudRepository<KafkaMessage, UUID> {
	// Additional custom queries if needed
}