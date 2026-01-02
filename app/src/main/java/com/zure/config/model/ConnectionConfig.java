package com.zure.config.model;

public record ConnectionConfig(
    String driver,
    String url,
    String user,
    String password
) {}
