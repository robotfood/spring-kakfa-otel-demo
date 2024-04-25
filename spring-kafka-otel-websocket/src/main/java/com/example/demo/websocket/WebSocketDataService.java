package com.example.demo.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketDataService {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketDataService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendDataToWebSocket(String data) {
        messagingTemplate.convertAndSend("/topic/data", data);
    }
}