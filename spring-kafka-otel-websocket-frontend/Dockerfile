# --- Stage 1: Download the OpenTelemetry Java agent ---
FROM alpine:3.20 AS otel-downloader

WORKDIR /otel
RUN apk add --no-cache wget
ARG OTEL_VERSION=1.25.0
RUN wget -q "https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v${OTEL_VERSION}/opentelemetry-javaagent.jar"

# --- Stage 2: Runtime image ---
FROM amazoncorretto:22-alpine

WORKDIR /app

COPY ./target/spring-kafka-otel-websocket-frontend-1.0.0.jar  /app/app.jar

RUN wget https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar

EXPOSE 8080

CMD ["java", "-javaagent:./opentelemetry-javaagent.jar", "-jar", "app.jar"]