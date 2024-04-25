package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
	public void sendMessageToKafkaTopic(@RequestParam("message") String message,
			@RequestParam(required = false, defaultValue = "0", value = "delay") int delay)
			throws InterruptedException {
		logger.info("Recieved message via REST: " + message);
		Thread.sleep(delay);
		this.producer.sendMessage(message);
	}
}