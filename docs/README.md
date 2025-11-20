# Getting Started

## What is this?

This is a project for demonstrating observability concepts. It contains a docker compose containing:

* OTEL Collector
* Grafana
* Grafana Tempo
* Prometheus
* Zookeeper
* Kafka
* CockroachDB (OSS version)
* A Kafka producer, which accepts messages via REST and publishes to a Kafka topic
* A Kafka consumer, which reads messages from a Kafka topic and writes to CockroachDB
* A websocket application, which reads messages from CockroachDB and publishes them to a websocket
* A front end that streams messages to a user from a websocket connection

## Features

*   **Distributed Tracing**: End-to-end tracing of requests across microservices using OpenTelemetry.
*   **Metrics**: Collection and visualization of application and system metrics.
*   **Logging**: Centralized logging for all services.
*   **Kafka Integration**: Demonstrates Kafka producer and consumer patterns.
*   **CockroachDB Integration**: Example of database interaction.
*   **Websockets**: Real-time data streaming to a frontend.
*   **Load Testing**: Using Locust for traffic generation.
*   **Containerization**: Docker and Kubernetes deployment with Helm.

## Pre-requisites

* Docker
* Docker Compose
* JDK 21

## Local Development Setup

### Compile the Java project

* mvn clean install

### Start Observability Stack with Docker Compose
* cd ./docker-compose/base-image && docker build --build-arg CORRETTO_VERSION=22-alpine --build-arg OPENTELEMETRY_JAVA_AGENT_VERSION=2.18.0 -f Dockerfile.base -t robotfood/java-otel-base:1.0.0 .
* cd ./docker-compose && docker-compose up -d

### Stop Observability Stack

* cd ./docker-compose && docker compose down

### Restart Observability Stack

* cd ./docker-compose
* docker compose down && docker compose build --no-cache && docker compose up -d

### Running Spring Boot Applications Locally

To run the Spring Boot applications locally, you need to provide the Kafka and CockroachDB connection details via environment variables.

1.  **Set Kafka Bootstrap Servers:**
    ```bash
    export SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092
    ```

2.  **Set CockroachDB Datasource URL:**
    ```bash
    export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:26257/testdb?sslmode=disable"
    ```

3.  **Run the application:**
    Navigate to the root directory of the specific application (e.g., `spring-kafka-otel-consumer`) and run:
    ```bash
    mvn spring-boot:run
    ```
    Alternatively, you can run from the project root:
    ```bash
    mvn -pl <module-name> spring-boot:run
    ```

### Shell into a container

* docker exec -it docker-compose-roach-1 /bin/sh

## Building and Pushing Docker Images

To build and push the Docker images for the Spring Boot applications to your private Docker Hub repository (`emmettmoore`), follow these steps:

1.  **Set your Docker Hub Token:** Ensure you have a Docker Hub access token. You'll need to set this as an environment variable named `DOCKER_HUB_TOKEN`.
    *   On Linux/macOS: `export DOCKER_HUB_TOKEN="your_docker_hub_token"`
    *   On Windows (Command Prompt): `set DOCKER_HUB_TOKEN="your_docker_hub_token"`
    *   On Windows (PowerShell): `$env:DOCKER_HUB_TOKEN="your_docker_hub_token"`

2.  **Build and Push Images:** Navigate to the root directory of your project and run the following Maven command:

    ```bash
    mvn spring-boot:build-image
    ```

    This command will build a Docker image for each of the Spring Boot modules (`spring-kafka-otel-consumer`, `spring-kafka-otel-producer`, `spring-kafka-otel-websocket`, and `spring-kafka-otel-websocket-frontend`) and push them to your Docker Hub repository (`emmettmoore/spring-kafka-otel-demo:<artifact-id>`).

## Deployment to Kubernetes (Helm)

### Install dependent charts
* helm dependency update ./helm
* 

### Create image pull secret
To create an image pull secret, refer to the Kubernetes documentation on creating `docker-registry` secrets.

### Install the chart
    * helm upgrade --install otel-demo ./helm --namespace otel-demo --create-namespace

## Usage / Accessing Services

### Port-forward to Grafana
export POD_NAME=$(kubectl --namespace otel-demo get pod -l "app.kubernetes.io/name=grafana,app.kubernetes.io/instance=kube-prometheus-stack" -oname)
kubectl --namespace otel-demo port-forward $POD_NAME 3000

### Start traffic via Locust (Fast Producer)

* http://localhost:8088

### Start traffic via Locust (Slow Producer)

* http://localhost:8089

### View the Websocket Frontend

* http://localhost:8094

### View the metrics

* http://localhost:8091/actuator/prometheus
* http://localhost:8092/actuator/prometheus

![HTTP metrics](./image.png)

![Kafka metrics](./image-1.png)

### View Tracing Data in Grafana

* http://localhost:3000

![Traces view 1](./image-2.png)

![Traces view 2](./image-3.png)

### View the CRDB Console
* http://localhost:9999/#/overview/list

# References
* https://github.com/prometheus-community/helm-charts