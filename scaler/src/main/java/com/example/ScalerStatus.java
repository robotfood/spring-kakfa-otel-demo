package com.example;

import lombok.Data;

@Data
public class ScalerStatus {
    private int replicas;
    private String lastScaleTime;
    private String phase;
}
