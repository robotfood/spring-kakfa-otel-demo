package com.example.demo;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class Producer {

	private static final Logger logger = LoggerFactory.getLogger(Producer.class);
	private static final String TOPIC = "users";

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	public void sendMessage(String message) {
		logger.info("Producing message " + message + " to topic " + TOPIC);

		ProducerRecord<String, String> kafkaMessageRecord = new ProducerRecord<>(TOPIC, "", message);
		int messageSize = kafkaMessageRecord.headers().toArray().length +
				kafkaMessageRecord.key().getBytes().length +
				kafkaMessageRecord.value().getBytes().length;

		logger.info("Message size: " + messageSize + " bytes");

		this.kafkaTemplate.send(kafkaMessageRecord);
	}
}