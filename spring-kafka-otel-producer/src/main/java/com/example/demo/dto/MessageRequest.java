package com.example.demo.dto;

import java.util.Optional;

public class MessageRequest {
    
    private String message;
    private Optional<Integer> delaySendSeconds = Optional.empty(); // Use Optional

    // Getters and setters
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Optional<Integer> getDelaySendSeconds() {
        return delaySendSeconds;
    }

    public void setDelaySendSeconds(Optional<Integer> delaySendSeconds) {
        if (delaySendSeconds.isPresent() && delaySendSeconds.get() <= 0) {
            throw new IllegalArgumentException("Delay must be a positive integer");
        }
        this.delaySendSeconds = delaySendSeconds;
    }
}