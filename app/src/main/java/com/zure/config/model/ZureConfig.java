package com.zure.config.model;

public record ZureConfig(
    ZureMeta zure,
    EndpointConfig source,
    EndpointConfig target,
    CompareConfig compare
) {}
