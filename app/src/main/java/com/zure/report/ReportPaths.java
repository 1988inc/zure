package com.zure.report;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ReportPaths {
  private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

  private ReportPaths() {}

  /** result/<usecase>_<yyyyMMddHHmmss>.html */
  public static Path htmlPath(String usecaseFileName, String generatedTimestamp) {
    String base = usecaseFileName.replaceFirst("\\.yml$", "");
    String file = base + "_" + generatedTimestamp + ".html";
    return Paths.get("result").resolve(file);
  }

  public static String nowTimestamp() {
    return LocalDateTime.now().format(TS);
  }
}
