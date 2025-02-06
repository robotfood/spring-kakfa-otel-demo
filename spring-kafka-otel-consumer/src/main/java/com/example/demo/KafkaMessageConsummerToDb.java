package com.example.demo;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.data.entities.KafkaMessage;


import com.example.demo.data.KafkaMessageRepository;

@Service
public class KafkaMessageConsummerToDb {

	private static final String TOPIC = "users";
	private final Logger logger = LoggerFactory.getLogger(KafkaMessageConsummerToDb.class);

	private final KafkaMessageRepository kafkaMessageRepository;

	public KafkaMessageConsummerToDb(KafkaMessageRepository kafkaMessageRepository) {
		this.kafkaMessageRepository = kafkaMessageRepository;
	}

	@KafkaListener(topics = TOPIC)
	// Maybe use the Jakarta Transactional annotation instead of the Spring one
	@Transactional
	public void listener(ConsumerRecord<String, String> kafkaRecord) {

		var messageValue = kafkaRecord.value();
		var messageTimestamp = kafkaRecord.timestamp();

		logger.info("Received message from users topic: " + messageValue);

		KafkaMessage message = new KafkaMessage();
		message.setMessageBody(kafkaRecord.value());
		message.setTimestamp(messageTimestamp);
		message.setTopic(TOPIC);

		logger.info("Writing message to the db");
		kafkaMessageRepository.save(message);
	}
}