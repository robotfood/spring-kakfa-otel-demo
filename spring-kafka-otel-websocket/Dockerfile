FROM amazoncorretto:22-alpine

WORKDIR /app

COPY ./target/spring-kafka-otel-websocket-1.0.0.jar  /app/app.jar

RUN wget https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar

EXPOSE 8080

CMD ["java", "-Dotel.service.name=websocket", "-Dotel.exporter.otlp.endpoint=http://otel-collector:4317", "-javaagent:./opentelemetry-javaagent.jar", "-jar", "app.jar"]