package com.zure.config.model;

public record CompareConfig(
    String on_duplicate_key // "error"(default) / "report"
) {
  public String modeOrDefault() {
    return (on_duplicate_key == null || on_duplicate_key.isBlank()) ? "error" : on_duplicate_key.trim();
  }

  public boolean isReport() {
    return "report".equalsIgnoreCase(modeOrDefault());
  }
}
