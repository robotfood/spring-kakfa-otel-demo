package com.example;

import lombok.Data;

@Data
public class ScalerSpec {
    private String deploymentName;
    private String namespace;
    private double scaleUpThreshold;
    private double scaleDownThreshold;
    private String metricsEndpoint;
    private int metricsPort;
}
