package com.zure.core.domain;

import java.util.List;
import java.util.Objects;

public record RecordKey(List<String> parts) {
  public RecordKey {
    Objects.requireNonNull(parts, "parts");
  }

  @Override
  public String toString() {
    return String.join("|", parts);
  }
}
