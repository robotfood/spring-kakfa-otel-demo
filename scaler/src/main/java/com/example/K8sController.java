package com.example;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.kubernetes.client.informers.SharedIndexInformer;
import io.fabric8.kubernetes.client.informers.ResourceEventHandler;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class K8sController {

    private static final Logger log = LoggerFactory.getLogger(K8sController.class);

    public static void main(String[] args) {
        try (KubernetesClient client = new KubernetesClientBuilder().build()) {
            SharedIndexInformer<Scaler> scalerInformer = client.resources(Scaler.class).inAnyNamespace().inform();

            scalerInformer.addEventHandler(new ResourceEventHandler<Scaler>() {
                private final ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();

                @Override
                public void onAdd(Scaler scaler) {
                    log.info("Scaler added: {}", scaler.getMetadata().getName());
                    scheduleScaling(scaler, client);
                }

                @Override
                public void onUpdate(Scaler oldScaler, Scaler newScaler) {
                    log.info("Scaler updated: {}", newScaler.getMetadata().getName());
                    scheduleScaling(newScaler, client);
                }

                @Override
                public void onDelete(Scaler scaler, boolean deletedFinalStateUnknown) {
                    log.info("Scaler deleted: {}", scaler.getMetadata().getName());
                    // You might want to stop the scheduled task here
                }

                private void scheduleScaling(Scaler scaler, KubernetesClient client) {
                    executorService.scheduleAtFixedRate(() -> scale(scaler, client), 0, 15, TimeUnit.SECONDS);
                }
            });

            log.info("Starting Scaler controller...");
            Thread.currentThread().join();
        }
        catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          log.error("Controller interrupted", e);
        }
    }

    public static void scale(Scaler scaler, KubernetesClient client) {
        ScalerSpec spec = scaler.getSpec();
        String deploymentName = spec.getDeploymentName();
        String namespace = spec.getNamespace();

        Deployment deployment = client.apps().deployments().inNamespace(namespace).withName(deploymentName).get();
        if (deployment == null) {
            log.error("Deployment not found: {}", deploymentName);
            return;
        }

        // Initialize status if it's null
        if (scaler.getStatus() == null) {
            scaler.setStatus(new ScalerStatus());
        }

        List<Pod> pods = client.pods().inNamespace(namespace).withLabelSelector(deployment.getSpec().getSelector()).list().getItems();
        double totalMetricValue = 0;
        int podCount = 0;
        boolean shouldScaleUp = false;

        OkHttpClient httpClient = new OkHttpClient();
        for (Pod pod : pods) {
            if (pod.getStatus().getPodIP() != null && !pod.getStatus().getPodIP().isEmpty()) {
                String url = "http://" + pod.getStatus().getPodIP() + ":" + spec.getMetricsPort() + spec.getMetricsEndpoint();
                Request request = new Request.Builder().url(url).build();
                try (Response response = httpClient.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String responseBody = response.body().string();
                        double metricValue = Double.parseDouble(responseBody);
                        if (metricValue > spec.getScaleUpThreshold()) {
                            shouldScaleUp = true;
                            break; // Exit loop early if we already know we need to scale up
                        }
                        totalMetricValue += metricValue;
                        podCount++;
                    }
                } catch (IOException | NumberFormatException e) {
                    log.error("Failed to get metric from pod {}: {}", pod.getMetadata().getName(), e.getMessage());
                }
            }
        }

        int currentReplicas = deployment.getSpec().getReplicas();
        scaler.getStatus().setReplicas(currentReplicas);
        scaler.getStatus().setPhase("Idle");

        if (shouldScaleUp) {
            int newReplicas = currentReplicas + 1;
            log.info("Scaling up {} to {} replicas.", deploymentName, newReplicas);
            client.apps().deployments().inNamespace(namespace).withName(deploymentName).scale(newReplicas);
            scaler.getStatus().setPhase("ScalingUp");
            scaler.getStatus().setLastScaleTime(new java.util.Date().toString());
        } else if (podCount > 0) {
            double averageMetric = totalMetricValue / podCount;
            log.info("Average metric for {}: {}", deploymentName, averageMetric);

            if (averageMetric < spec.getScaleDownThreshold()) {
                int newReplicas = Math.max(1, currentReplicas - 1);
                if (newReplicas < currentReplicas) {
                    log.info("Scaling down {} to {} replicas.", deploymentName, newReplicas);
                    client.apps().deployments().inNamespace(namespace).withName(deploymentName).scale(newReplicas);
                    scaler.getStatus().setPhase("ScalingDown");
                    scaler.getStatus().setLastScaleTime(new java.util.Date().toString());
                }
            }
        }

        client.resources(Scaler.class).inNamespace(scaler.getMetadata().getNamespace()).withName(scaler.getMetadata().getName()).updateStatus(scaler);
    }
}
