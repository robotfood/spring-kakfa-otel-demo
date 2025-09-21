# K8s Scaler

This project is a simple Kubernetes controller that scales a deployment up or down based on a custom metric exposed by the pods of that deployment.

## How it works

The controller introduces a new Custom Resource Definition (CRD), `Scaler`, which allows you to define the scaling parameters for a target deployment.

The controller watches for `Scaler` resources. For each `Scaler` resource, it periodically fetches a metric from all pods in the target deployment. It then decides whether to scale based on the following logic:

*   **Scale Up**: If **at least one** pod has a metric value that exceeds the `scaleUpThreshold`, the controller will scale up the deployment by one replica.
*   **Scale Down**: If no pods are above the scale-up threshold, the controller calculates the **average** metric value of all pods. If this average is below the `scaleDownThreshold`, the controller will scale down the deployment by one replica.

## Prerequisites

*   Java 11 or higher
*   Maven
*   Docker
*   A Kubernetes cluster (e.g., Minikube, Docker Desktop)
*   `kubectl` configured to connect to your cluster

## Getting Started

### 1. Apply the Custom Resource Definition (CRD)

Before you can use the `Scaler` resource, you need to apply the CRD to your cluster. This only needs to be done once.

```sh
kubectl apply -f scaler-crd.yaml
```

### 2. Build and Push the Docker Image

Build the controller's Docker image and push it to a container registry of your choice.

```sh
docker build -t your-repo/k8s-scaler:latest .
docker push your-repo/k8s-scaler:latest
```

### 3. Deploy the Controller

Update the `image` field in `deployment.yaml` to point to the image you just pushed, then deploy the controller to your cluster.

```sh
kubectl apply -f deployment.yaml
```

### 4. Configure and Deploy a `Scaler`

Edit the `scaler-sample.yaml` file to match your environment. Update the `deploymentName`, `namespace`, and other scaling parameters.

Then, apply the `Scaler` resource to your cluster.

```sh
kubectl apply -f scaler-sample.yaml
```

The controller will now start monitoring your deployment and scaling it as needed.

## Configuration

The `Scaler` resource has the following configuration options in its `spec`:

*   `deploymentName`: The name of the deployment to scale.
*   `namespace`: The namespace of the deployment to scale.
*   `scaleUpThreshold`: The metric value above which the controller will scale up the deployment.
*   `scaleDownThreshold`: The metric value below which the controller will scale down the deployment.
*   `metricsEndpoint`: The path to the metrics endpoint on the pods (e.g., `/metrics`).
*   `metricsPort`: The port on which the metrics endpoint is exposed.

## Status

The controller reports the state of its operations in the `status` field of the `Scaler` resource. You can inspect this by running:

```sh
kubectl get scaler <your-scaler-name> -o yaml
```

The `status` field contains the following information:

*   `replicas`: The current number of replicas of the target deployment.
*   `phase`: The current phase of the controller. Can be `Idle`, `ScalingUp`, or `ScalingDown`.
*   `lastScaleTime`: The timestamp of the last scaling event.
