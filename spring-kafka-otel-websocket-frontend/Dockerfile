# Compose mounts the OpenTelemetry agent at /opentelemetry-javaagent.jar
FROM amazoncorretto:21-alpine

COPY ./target/spring-kafka-otel-websocket-frontend-*.jar  /app/app.jar

EXPOSE 8080

CMD ["java", "-javaagent:/opentelemetry-javaagent.jar", "-jar", "/app/app.jar"]