package com.zure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.zure.config.model.ZureConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigLoader {
  private ConfigLoader() {}

  public static ZureConfig load(Path ymlPath) throws IOException {
    ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
    mapper.findAndRegisterModules();

    try (var in = Files.newInputStream(ymlPath)) {
      return mapper.readValue(in, ZureConfig.class);
    }
  }
}
