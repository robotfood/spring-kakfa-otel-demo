package com.example.demo.dto;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MessageRequestTest {

    @Test
    public void testGetMessage() {
        MessageRequest messageRequest = new MessageRequest();
        messageRequest.setMessage("Hello, Kafka!");
        assertEquals("Hello, Kafka!", messageRequest.getMessage());
    }

    @Test
    public void testSetMessage() {
        MessageRequest messageRequest = new MessageRequest();
        messageRequest.setMessage("Hello, Kafka!");
        assertEquals("Hello, Kafka!", messageRequest.getMessage());
    }

    @Test
    public void testGetDelaySendSeconds() {
        MessageRequest messageRequest = new MessageRequest();
        messageRequest.setDelaySendSeconds(Optional.of(10));
        assertTrue(messageRequest.getDelaySendSeconds().isPresent());
        assertEquals(10, messageRequest.getDelaySendSeconds().get());
    }

    @Test
    public void testSetDelaySendSeconds() {
        MessageRequest messageRequest = new MessageRequest();
        messageRequest.setDelaySendSeconds(Optional.of(10));
        assertTrue(messageRequest.getDelaySendSeconds().isPresent());
        assertEquals(10, messageRequest.getDelaySendSeconds().get());
    }

    @Test
    public void testDefaultDelaySendSeconds() {
        MessageRequest messageRequest = new MessageRequest();
        assertTrue(messageRequest.getDelaySendSeconds().isEmpty());
    }

    @Test
    public void testSetDelaySendSecondsWithNegativeValue() {
        MessageRequest messageRequest = new MessageRequest();
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            messageRequest.setDelaySendSeconds(Optional.of(-1));
        });
        assertEquals("Delay must be a positive integer", exception.getMessage());
    }

    @Test
    public void testSetDelaySendSecondsWithZeroValue() {
        MessageRequest messageRequest = new MessageRequest();
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            messageRequest.setDelaySendSeconds(Optional.of(0));
        });
        assertEquals("Delay must be a positive integer", exception.getMessage());
    }
}