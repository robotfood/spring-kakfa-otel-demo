package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/kafka")
public class KafkaController {

	private final Logger logger = LoggerFactory.getLogger(KafkaController.class);
	private final Producer producer;

	KafkaController(Producer producer) {
		this.producer = producer;
	}

	@GetMapping(value = "/publish")
	public ResponseEntity sendMessageToKafkaTopic(@RequestParam("message") String message,
			@RequestParam(required = false, defaultValue = "0", value = "delay") int delay)
			throws InterruptedException {
		logger.info("Recieved message via REST: {}", message);
		Thread.sleep(delay);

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
		int randomNumber = (int) (Math.random() * 100);

		// Throw an exception 10% of the time (when randomNumber is less than or equal
		// to 10)
		if (randomNumber <= 10) {
			throw new RuntimeException("Random exception thrown!");
		}
	}
}