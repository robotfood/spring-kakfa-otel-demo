package com.example;

import io.fabric8.kubernetes.api.model.PodBuilder;
import io.fabric8.kubernetes.api.model.PodStatusBuilder;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.api.model.apps.DeploymentBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.server.mock.EnableKubernetesMockClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@EnableKubernetesMockClient(crud = true)
class K8sControllerTest {

    private KubernetesClient client;
    private MockWebServer mockWebServer;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testScaleUp() {
        // Given
        mockWebServer.enqueue(new MockResponse().setBody("0.9"));
        String podIp = mockWebServer.getHostName();

        Deployment deployment = new DeploymentBuilder()
                .withNewMetadata().withName("test-deployment").withNamespace("test").endMetadata()
                .withNewSpec().withReplicas(1).withNewSelector().addToMatchLabels("app", "test").endSelector().endSpec()
                .build();
        client.apps().deployments().inNamespace("test").create(deployment);

        client.pods().inNamespace("test").create(new PodBuilder()
                .withNewMetadata().withName("test-pod-1").withLabels(java.util.Collections.singletonMap("app", "test")).endMetadata()
                .withNewStatus().withPodIP(podIp).endStatus()
                .build());

        Scaler scaler = new Scaler();
        scaler.setSpec(new ScalerSpec());
        scaler.setMetadata(new io.fabric8.kubernetes.api.model.ObjectMetaBuilder().withName("test-scaler").withNamespace("test").build());
        scaler.getSpec().setDeploymentName("test-deployment");
        scaler.getSpec().setNamespace("test");
        scaler.getSpec().setScaleUpThreshold(0.8);
        scaler.getSpec().setScaleDownThreshold(0.2);
        scaler.getSpec().setMetricsEndpoint("/");
        scaler.getSpec().setMetricsPort(mockWebServer.getPort());

        client.resources(Scaler.class).inNamespace("test").create(scaler);

        // When
        K8sController.scale(scaler, client);

        // Then
        Deployment updatedDeployment = client.apps().deployments().inNamespace("test").withName("test-deployment").get();
        assertEquals(2, updatedDeployment.getSpec().getReplicas());
    }

    @Test
    void testScaleDown() {
        // Given
        mockWebServer.enqueue(new MockResponse().setBody("0.1"));
        String podIp = mockWebServer.getHostName();

        Deployment deployment = new DeploymentBuilder()
                .withNewMetadata().withName("test-deployment").withNamespace("test").endMetadata()
                .withNewSpec().withReplicas(2).withNewSelector().addToMatchLabels("app", "test").endSelector().endSpec()
                .build();
        client.apps().deployments().inNamespace("test").create(deployment);

        client.pods().inNamespace("test").create(new PodBuilder()
                .withNewMetadata().withName("test-pod-1").withLabels(java.util.Collections.singletonMap("app", "test")).endMetadata()
                .withNewStatus().withPodIP(podIp).endStatus()
                .build());

        Scaler scaler = new Scaler();
        scaler.setSpec(new ScalerSpec());
        scaler.setMetadata(new io.fabric8.kubernetes.api.model.ObjectMetaBuilder().withName("test-scaler").withNamespace("test").build());
        scaler.getSpec().setDeploymentName("test-deployment");
        scaler.getSpec().setNamespace("test");
        scaler.getSpec().setScaleUpThreshold(0.8);
        scaler.getSpec().setScaleDownThreshold(0.2);
        scaler.getSpec().setMetricsEndpoint("/");
        scaler.getSpec().setMetricsPort(mockWebServer.getPort());

        client.resources(Scaler.class).inNamespace("test").create(scaler);

        // When
        K8sController.scale(scaler, client);

        // Then
        Deployment updatedDeployment = client.apps().deployments().inNamespace("test").withName("test-deployment").get();
        assertEquals(1, updatedDeployment.getSpec().getReplicas());
    }

    @Test
    void testNoOp() {
        // Given
        mockWebServer.enqueue(new MockResponse().setBody("0.5"));
        String podIp = mockWebServer.getHostName();

        Deployment deployment = new DeploymentBuilder()
                .withNewMetadata().withName("test-deployment").withNamespace("test").endMetadata()
                .withNewSpec().withReplicas(2).withNewSelector().addToMatchLabels("app", "test").endSelector().endSpec()
                .build();
        client.apps().deployments().inNamespace("test").create(deployment);

        client.pods().inNamespace("test").create(new PodBuilder()
                .withNewMetadata().withName("test-pod-1").withLabels(java.util.Collections.singletonMap("app", "test")).endMetadata()
                .withNewStatus().withPodIP(podIp).endStatus()
                .build());

        Scaler scaler = new Scaler();
        scaler.setSpec(new ScalerSpec());
        scaler.setMetadata(new io.fabric8.kubernetes.api.model.ObjectMetaBuilder().withName("test-scaler").withNamespace("test").build());
        scaler.getSpec().setDeploymentName("test-deployment");
        scaler.getSpec().setNamespace("test");
        scaler.getSpec().setScaleUpThreshold(0.8);
        scaler.getSpec().setScaleDownThreshold(0.2);
        scaler.getSpec().setMetricsEndpoint("/");
        scaler.getSpec().setMetricsPort(mockWebServer.getPort());

        client.resources(Scaler.class).inNamespace("test").create(scaler);

        // When
        K8sController.scale(scaler, client);

        // Then
        Deployment updatedDeployment = client.apps().deployments().inNamespace("test").withName("test-deployment").get();
        assertEquals(2, updatedDeployment.getSpec().getReplicas());
    }
}
