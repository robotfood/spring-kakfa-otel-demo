FROM amazoncorretto:22-alpine

WORKDIR /app

COPY ./target/spring-kafka-otel-websocket-frontend-1.0.0.jar  /app/app.jar

RUN wget https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar

EXPOSE 8080

CMD ["java", "-javaagent:./opentelemetry-javaagent.jar", "-jar", "app.jar"]