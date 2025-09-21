package com.example;

import io.fabric8.kubernetes.api.model.Namespaced;
import io.fabric8.kubernetes.client.CustomResource;
import io.fabric8.kubernetes.model.annotation.Group;
import io.fabric8.kubernetes.model.annotation.Version;

@Group("scaler.example.com")
@Version("v1")
public class Scaler extends CustomResource<ScalerSpec, ScalerStatus> implements Namespaced {
}
