package com.example.demo;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ProducerTest {

    @Mock
    private KafkaTemplate<String, String> mockKafkaTemplate;

    @InjectMocks
    private Producer producer;

    @Captor
    private ArgumentCaptor<ProducerRecord<String, String>> producerRecordCaptor;

    private static final String TOPIC = "users";

    @Test
    void sendMessage_shouldSendRecordToKafkaTemplateWithCorrectTopicAndMessage() {
        // Given
        String testMessage = "Hello Kafka!";

        // When
        producer.sendMessage(testMessage);

        // Then
        verify(mockKafkaTemplate).send(producerRecordCaptor.capture());
        ProducerRecord<String, String> capturedRecord = producerRecordCaptor.getValue();

        assertEquals(TOPIC, capturedRecord.topic(), "Topic should match the expected topic.");
        assertEquals(testMessage, capturedRecord.value(), "Message value should match the input message.");
        assertEquals("", capturedRecord.key(), "Key should be an empty string as per implementation.");
    }
}