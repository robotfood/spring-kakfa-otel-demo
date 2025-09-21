# Build stage
FROM maven:3.8.4-openjdk-11 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package

# Final stage
FROM openjdk:11-jre-slim
WORKDIR /app
COPY --from=builder /app/target/k8s-scaler-1.0-SNAPSHOT.jar .
CMD ["java", "-jar", "k8s-scaler-1.0-SNAPSHOT.jar"]
