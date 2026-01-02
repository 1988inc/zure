package com.zure.config.model;

import java.util.Map;

public record MappingConfig(
    Map<String, String> key,
    Map<String, String> attributes
) {}
