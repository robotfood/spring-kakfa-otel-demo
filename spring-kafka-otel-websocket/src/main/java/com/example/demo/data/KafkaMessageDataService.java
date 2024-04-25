package com.example.demo.data;

import org.springframework.stereotype.Service;

@Service
public class KafkaMessageDataService {

	private final KafkaMessageRepository kafkaMessageRepository;

	public KafkaMessageDataService(KafkaMessageRepository kafkaMessageRepository) {
		this.kafkaMessageRepository = kafkaMessageRepository;
	}

	public Iterable<KafkaMessage> lookFoMessages() {
		return kafkaMessageRepository.findAll();
	}
}
