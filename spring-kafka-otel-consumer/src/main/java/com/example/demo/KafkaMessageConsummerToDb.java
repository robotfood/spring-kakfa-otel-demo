package com.example.demo;

import java.time.Instant;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.data.entities.KafkaMessageEntity;
import com.example.demo.data.entities.UpdateTimeEntity;
import com.example.demo.repository.KafkaMessageRepository;
import com.example.demo.repository.UpdateTimeRepository;

@Service
public class KafkaMessageConsummerToDb {

	// Consider making this dynamic if you listen to multiple topics
	// private static final String TOPIC = "users";
	private final Logger logger = LoggerFactory.getLogger(KafkaMessageConsummerToDb.class);

	private final KafkaMessageRepository kafkaMessageRepository;
	private final UpdateTimeRepository updateTimeRepository; // <-- Inject the new repository

	// Update the constructor to inject UpdateTimeRepository
	public KafkaMessageConsummerToDb(KafkaMessageRepository kafkaMessageRepository,
									 UpdateTimeRepository updateTimeRepository) {
		this.kafkaMessageRepository = kafkaMessageRepository;
		this.updateTimeRepository = updateTimeRepository; // <-- Assign the injected repository
	}

	// Assuming you might listen to more topics, let's use the actual topic from the record
	@KafkaListener(topics = "${app.kafka.topic.users:users}") // Example using property or default "users"
	@Transactional // Ensures both saves happen in one transaction
	public void listener(ConsumerRecord<String, String> kafkaRecord) {

		var messageValue = kafkaRecord.value();
		var messageTopic = kafkaRecord.topic(); // <-- Get the actual topic from the record

		long messageTimestampMillis = kafkaRecord.timestamp(); // Get the long timestamp from Kafka

		logger.info("Received message from {} topic: {}", messageTopic, messageValue);

		// 1. Save the individual message
		KafkaMessageEntity message = new KafkaMessageEntity();
		message.setMessageBody(kafkaRecord.value());
		message.setTimestamp(messageTimestampMillis);
		message.setTopic(messageTopic); // Use the actual topic
		logger.info("Writing message to the db");
		kafkaMessageRepository.save(message);


		// 2. Upsert the last update time for this topic
		logger.info("Updating last update timestamp for topic: {}", messageTopic);
		UpdateTimeEntity update = new UpdateTimeEntity();
		update.setTopic(messageTopic); // Set the topic (which is the ID)
		update.setTimestamp(Instant.ofEpochMilli(messageTimestampMillis)); 
		
		// Use the correct repository. save() will INSERT if topic doesn't exist,
		// or UPDATE if it does, because 'topic' is the @Id.
		updateTimeRepository.save(update);
		logger.info("Successfully updated/inserted last update time for topic: {}", messageTopic);

	}
}
