package com.example.demo.data.entities;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "kafka_message")
public class KafkaMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private UUID messageId;

	private String topic;
	private String messageBody;
	private long timestamp;

	public void setTopic(String topic) {
		this.topic = topic;
	}

	public void setMessageBody(String messageBody) {
		this.messageBody = messageBody;
	}

	public String getTopic() {
		return topic;
	}

	public String getMessageBody() {
		return messageBody;
	}

	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}

	public long getTimestamp() {
		return timestamp;
	}
}