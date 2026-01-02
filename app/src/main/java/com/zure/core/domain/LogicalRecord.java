package com.zure.core.domain;

import java.util.Map;
import java.util.Objects;

public record LogicalRecord(RecordKey key, Map<String, String> attributes) {
  public LogicalRecord {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(attributes, "attributes");
  }
}
