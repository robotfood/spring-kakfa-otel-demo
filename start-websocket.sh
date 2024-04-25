#!/bin/sh
java -javaagent:./opentelemetry-javaagent.jar -Dotel.service.name=spring-kafka-demo-websocket -Dotel.exporter.otlp.endpoint=http://localhost:14317 -jar ./spring-kafka-otel-websocket/target/spring-kafka-otel-websocket-1.0.0.jar
