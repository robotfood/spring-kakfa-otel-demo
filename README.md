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

## Pre-requisites

* Docker
* Docker Compose
* JDK 21

## How To Run?

### Compile the Java project

* mvn clean install

### Start Observability Stack

* cd ./docker-compose && docker-compose up -d

### Stop Observability Stack

* cd ./docker-compose && docker compose down

### Restart Observability Stack

* cd ./docker-compose
* docker compose down && docker compose build --no-cache && docker compose up -d

### Shell into a container

* docker exec -it docker-compose-roach-1 /bin/sh

### Building and Pushing Docker Images

To build and push the Docker images for the Spring Boot applications to your private Docker Hub repository (`emmettmoore`), follow these steps:

1.  **Set your Docker Hub Token:** Ensure you have a Docker Hub access token. You'll need to set this as an environment variable named `DOCKER_HUB_TOKEN`.
    *   On Linux/macOS: `export DOCKER_HUB_TOKEN="your_docker_hub_token"`
    *   On Windows (Command Prompt): `set DOCKER_HUB_TOKEN="your_docker_hub_token"`
    *   On Windows (PowerShell): `$env:DOCKER_HUB_TOKEN="your_docker_hub_token"`
    *   dckr_pat_QBJgOcvZ6Xzc8DNnf3921InfNCs

2.  **Build and Push Images:** Navigate to the root directory of your project and run the following Maven command:

    ```bash
    mvn spring-boot:build-image
    ```

    This command will build a Docker image for each of the Spring Boot modules (`spring-kafka-otel-consumer`, `spring-kafka-otel-producer`, `spring-kafka-otel-websocket`, and `spring-kafka-otel-websocket-frontend`) and push them to your Docker Hub repository (`emmettmoore/spring-kafka-otel-demo:<artifact-id>`).

### Start the demo apps via Maven

* mvn -pl spring-kafka-otel-consumer -am spring-boot:run -javaagent:./opentelemetry-javaagent.jar -Dotel.service.name=spring-kafka-demo -Dotel.exporter otlp.endpoint=<http://localhost:14317>

* mvn -pl spring-kafka-otel-producer -am spring-boot:run

### Start traffic via Locust (Fast Producer)

* http://localhost:8088

### Start traffic via Locust (Slow Producer)

* http://localhost:8089


### View the Websocket Frontend

* http://localhost:8094

### View the metrics

* http://localhost:8091/actuator/prometheus
* http://localhost:8092/actuator/prometheus

![HTTP metrics](./docs/image.png)

![Kafka metrics](./docs/image-1.png)

### View Tracing Data in Grafana

* http://localhost:3000

![Traces view 1](./docs/image-2.png)

![Traces view 2](./docs/image-3.png)

### View the CRDB Console
* http://localhost:9999/#/overview/list

## How to install the Helm Chart

### Create image pull secret
kubectl create secret docker-registry regcred \
--docker-server=https://index.docker.io/v1/ \
--docker-username=emmettmoore \
--docker-password=dckr_pat_QBJgOcvZ6Xzc8DNnf3921InfNCs \
--docker-email=emmett.v.moore@gmail.com

### Install the chart
    * helm upgrade --install spring-kakfa-otel-demo ./helm