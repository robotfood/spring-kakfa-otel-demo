package com.example.demo.data;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.example.demo.data.entities.KafkaMessage;

public interface KafkaMessageRepository extends CrudRepository<KafkaMessage, UUID> {
	// Additional custom queries if needed
}