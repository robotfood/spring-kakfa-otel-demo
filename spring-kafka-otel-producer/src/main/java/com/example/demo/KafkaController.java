package com.example.demo;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.MessageRequest;

@RestController
@RequestMapping("api/v1/kafka")
public class KafkaController {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final Logger logger = LoggerFactory.getLogger(KafkaController.class);
    private final Producer producer;

    KafkaController(Producer producer) {
        this.producer = producer;
    }

    @PostMapping("/publish")
    public ResponseEntity<String> sendMessageToKafkaTopic(@RequestBody MessageRequest messageRequest) {
		
		var message = messageRequest.getMessage();
		Optional<Integer> delaySendSeconds = messageRequest.getDelaySendSeconds();

		logger.info("Received message via REST: {}", message);

		try {
			if(delaySendSeconds.isPresent()) {	
				Thread.sleep(delaySendSeconds.get().intValue() * 1000);
			}
		} catch (InterruptedException e) {
			logger.error("Failed to delay message send", e);
		}

        this.kafkaTemplate.send("your_topic_name", messageRequest.getMessage());

        try {
            maybeThrowException();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error occurred!");
        }

        this.producer.sendMessage(message);
        return ResponseEntity.status(HttpStatus.OK).body("ok!");
    }

    public static void maybeThrowException() {
        // Generate a random number between 1 and 100
        var randomNumber = (int) (ThreadLocalRandom.current().nextDouble() * 100);

        // Throw an exception 10% of the time (when randomNumber is less than or equal
        // to 10)
        if (randomNumber <= 10) {
            throw new RuntimeException("Random exception thrown!");
        }
    }
}