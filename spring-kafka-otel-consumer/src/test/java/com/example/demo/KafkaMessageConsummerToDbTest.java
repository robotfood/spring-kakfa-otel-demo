package com.example.demo;

import com.example.demo.data.entities.KafkaMessageEntity;
import com.example.demo.data.entities.UpdateTimeEntity;
import com.example.demo.repository.KafkaMessageRepository;
import com.example.demo.repository.UpdateTimeRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class KafkaMessageConsummerToDbTest {

    @Mock
    private KafkaMessageRepository mockKafkaMessageRepository;

    @Mock
    private UpdateTimeRepository mockUpdateTimeRepository;

    private KafkaMessageConsummerToDb kafkaMessageConsumerToDb;

    @BeforeEach
    void setUp() {
        kafkaMessageConsumerToDb = new KafkaMessageConsummerToDb(mockKafkaMessageRepository, mockUpdateTimeRepository);
    }

    @Test
    void listener_shouldSaveMessageAndUpsertUpdateTime() {
        // Given
        String topic = "test-topic";
        String key = "test-key";
        String value = "test-message-value";
        long timestamp = System.currentTimeMillis();
        int partition = 0;
        long offset = 1L;

        ConsumerRecord<String, String> consumerRecord = new ConsumerRecord<>(
                topic,
                partition,
                offset,
                timestamp,
                org.apache.kafka.common.record.TimestampType.CREATE_TIME,
                0,  // serializedKeySize
                0,  // serializedValueSize
                key,
                value,
                new org.apache.kafka.common.header.internals.RecordHeaders(),
                java.util.Optional.empty()
        );

        // When
        kafkaMessageConsumerToDb.listener(consumerRecord);

        // Then
        // 1. Verify KafkaMessageEntity save
        ArgumentCaptor<KafkaMessageEntity> messageEntityCaptor = ArgumentCaptor.forClass(KafkaMessageEntity.class);
        verify(mockKafkaMessageRepository).save(messageEntityCaptor.capture());

        KafkaMessageEntity savedMessage = messageEntityCaptor.getValue();
        assertEquals(value, savedMessage.getMessageBody());
        assertEquals(timestamp, savedMessage.getTimestamp());
        assertEquals(topic, savedMessage.getTopic());

        // 2. Verify UpdateTimeEntity save (upsert)
        ArgumentCaptor<UpdateTimeEntity> updateTimeEntityCaptor = ArgumentCaptor.forClass(UpdateTimeEntity.class);
        verify(mockUpdateTimeRepository).save(updateTimeEntityCaptor.capture());

        UpdateTimeEntity savedUpdateTime = updateTimeEntityCaptor.getValue();
        assertEquals(topic, savedUpdateTime.getTopic());
        assertEquals(Instant.ofEpochMilli(timestamp), savedUpdateTime.getTimestamp());
    }
}