# Getting Started

# Start Observability Stack

cd ./docker-compose
docker-compose up -d
docker compose down && clear && docker compose up -d

# Shell into a container

docker exec -it docker-compose-roach-1 /bin/sh

SELECT *  from testdb.kafka_message;

# Build the applicaiton

mvn clean install -DskipTests

# Start the demo app with the OTEL agent

./start-producer.sh
./start-consumer.sh
./start-websocket.sh

# Start the demo apps via Maven

mvn -pl spring-kafka-otel-consumer -am spring-boot:run -javaagent:./opentelemetry-javaagent.jar -Dotel.service.name=spring-kafka-demo -Dotel.exporter otlp.endpoint=<http://localhost:14317>

mvn -pl spring-kafka-otel-producer -am spring-boot:run

# Post a message to the producer

<http://localhost:8383/kafka/publish?message=abc123>

# View the websocket GUI

<http://localhost:8585>

# View the metrics

<http://localhost:8383/actuator/prometheus>
<http://localhost:8282/actuator/prometheus>

# View the traces

<http://localhost:3000>

### Reference Documentation

For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/docs/3.1.2/maven-plugin/reference/html/)
* [Create an OCI image](https://docs.spring.io/spring-boot/docs/3.1.2/maven-plugin/reference/html/#build-image)
* [Spring Boot DevTools](https://docs.spring.io/spring-boot/docs/3.1.2/reference/htmlsingle/index.html#using.devtools)
* [Spring for Apache Kafka](https://docs.spring.io/spring-boot/docs/3.1.2/reference/htmlsingle/index.html#messaging.kafka)
* [Apache Kafka Streams Support](https://docs.spring.io/spring-kafka/docs/current/reference/html/#streams-kafka-streams)
* [Apache Kafka Streams Binding Capabilities of Spring Cloud Stream](https://docs.spring.io/spring-cloud-stream/docs/current/reference/htmlsingle/index.html#_kafka_streams_binding_capabilities_of_spring_cloud_stream)
* [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/3.1.2/reference/htmlsingle/index.html#actuator)
* [Spring Web](https://docs.spring.io/spring-boot/docs/3.1.2/reference/htmlsingle/index.html#web)

### Guides

The following guides illustrate how to use some features concretely:

* [Samples for using Apache Kafka Streams with Spring Cloud stream](https://github.com/spring-cloud/spring-cloud-stream-samples/tree/master/kafka-streams-samples)
* [Building a RESTful Web Service with Spring Boot Actuator](https://spring.io/guides/gs/actuator-service/)
* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
