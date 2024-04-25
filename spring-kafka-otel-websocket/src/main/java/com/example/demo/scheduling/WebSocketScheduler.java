package com.example.demo.scheduling;

import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.demo.data.KafkaMessage;
import com.example.demo.data.KafkaMessageRepository;

@Component
public class WebSocketScheduler {

    private final Logger logger = LoggerFactory.getLogger(WebSocketScheduler.class);

    @Autowired
    KafkaMessageRepository kafkaMessageRepository;

    int numberOfMessages = 0;

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public WebSocketScheduler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Scheduled(fixedDelay = 10000)
    public void pushDataToWebSocket() {

        Iterable<KafkaMessage> kafkaMessages = kafkaMessageRepository.findAll();

        if ((numberOfMessages == 0) || (numberOfMessages != countMessages(kafkaMessages))) {
            numberOfMessages = countMessages(kafkaMessages);
            logger.info("Pushing to the websocket.");

            messagingTemplate.convertAndSend("/topic/data", kafkaMessages);
        } else {
            logger.info("Nothing to push.");
        }
    }

    private int countMessages(Iterable<KafkaMessage> kafkaMessages) {
        return Long.valueOf(StreamSupport.stream(kafkaMessages.spliterator(), false).count()).intValue();
    }
}
