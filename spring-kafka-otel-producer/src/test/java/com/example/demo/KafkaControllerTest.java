// package com.example.demo;

// import com.example.demo.dto.MessageRequest;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.ArgumentCaptor;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.kafka.core.KafkaTemplate;

// import java.util.Optional;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.*;

// public class KafkaControllerTest {

//     @Mock
//     private KafkaTemplate<String, String> kafkaTemplate;

//     @Mock
//     private Producer producer;

//     private KafkaController kafkaController;

//     @BeforeEach
//     public void setUp() {
//         MockitoAnnotations.openMocks(this);
//         kafkaController = new KafkaController(producer);
//         kafkaController.setKafkaTemplate(kafkaTemplate); // Manually inject the mock
//     }

//     @Test
//     public void testSendMessageToKafkaTopicWithoutDelay() {
//         MessageRequest messageRequest = new MessageRequest();
//         messageRequest.setMessage("Hello, Kafka!");

//         ResponseEntity<String> response = kafkaController.sendMessageToKafkaTopic(messageRequest);

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertEquals("ok!", response.getBody());

//         ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
//         verify(kafkaTemplate, times(1)).send(eq("your_topic_name"), messageCaptor.capture());
//         assertEquals("Hello, Kafka!", messageCaptor.getValue());
//     }

//     @Test
//     public void testSendMessageToKafkaTopicWithDelay() throws InterruptedException {
//         MessageRequest messageRequest = new MessageRequest();
//         messageRequest.setMessage("Hello, Kafka!");
//         messageRequest.setDelaySendSeconds(Optional.of(1));

//         ResponseEntity<String> response = kafkaController.sendMessageToKafkaTopic(messageRequest);

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertEquals("ok!", response.getBody());

//         ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
//         verify(kafkaTemplate, times(1)).send(eq("your_topic_name"), messageCaptor.capture());
//         assertEquals("Hello, Kafka!", messageCaptor.getValue());
//     }

//     @Test
//     public void testSendMessageToKafkaTopicWithException() {
//         MessageRequest messageRequest = new MessageRequest();
//         messageRequest.setMessage("Hello, Kafka!");

//         doThrow(new RuntimeException("Random exception thrown!")).when(producer).sendMessage(anyString());

//         ResponseEntity<String> response = kafkaController.sendMessageToKafkaTopic(messageRequest);

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertEquals("Internal server error occurred!", response.getBody());
//     }
// }