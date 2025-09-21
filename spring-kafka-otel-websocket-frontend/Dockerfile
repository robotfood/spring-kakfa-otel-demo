FROM robotfood/java-otel-base:1.0.0

COPY ./target/spring-kafka-otel-websocket-frontend-1.0.0.jar  /app/app.jar

EXPOSE 8080

CMD ["java", "-javaagent:/opentelemetry-javaagent.jar", "-jar", "/app/app.jar"]