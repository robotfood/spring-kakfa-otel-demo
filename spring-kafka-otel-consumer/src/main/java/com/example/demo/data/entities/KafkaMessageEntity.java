package com.example.demo.data.entities;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "kafka_message")
public class KafkaMessageEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private UUID messageId;

	private String topic;

	private String messageBody;

	private long timestamp;
}