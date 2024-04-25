#!/bin/sh
java -javaagent:./opentelemetry-javaagent.jar -Dotel.service.name=spring-kafka-demo-websocket-frontend -Dotel.exporter.otlp.endpoint=http://localhost:14317 -jar ./spring-kafka-otel-websocket-frontend/target/spring-kafka-otel-websocket-frontend-1.0.0.jar
