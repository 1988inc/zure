package com.zure.config.model;

public record EndpointConfig(
    String type,
    ConnectionConfig connection,
    String query,
    MappingConfig mapping
) {}
