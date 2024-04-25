package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebSocketController {

    private final Logger logger = LoggerFactory.getLogger(WebSocketController.class);

    @GetMapping("/")
    public String index(Model model) {
        // You can add any other model attributes needed for your view
        return "index";
    }

    @MessageMapping("/sendData") // This maps to your WebSocket endpoint
    public void receiveDataFromWebSocket(String data) {
        // This method receives data from the WebSocket and can perform further
        // processing if needed
        // For this example, we'll just log it
        logger.info("Received data from WebSocket: " + data);
    }
}