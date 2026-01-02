package com.zure.report;

import com.zure.config.model.ZureConfig;
import com.zure.core.diff.Diff;
import com.zure.core.diff.DiffResult;
import com.zure.core.diff.DiffType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public final class HtmlReportWriter {

  private static final String TEMPLATE_RESOURCE = "/report/zure-report-template.html";
  private static final String DEFAULT_PROJECT_URL = "https://github.com/ikeda8819/zure";
  private static final String DEFAULT_CONTACT_URL = "https://1988-it.com/";

  private HtmlReportWriter() {}

  /**
   * 本番: DiffResult をHTMLに埋めて result/ に出力する
   */
  public static Path write(String usecaseFileName, ZureConfig cfg, DiffResult result,
                           int sourceRows, int targetRows) throws IOException {

    String generated = ReportPaths.nowTimestamp();
    String template = loadTemplate();

    String html = render(template, usecaseFileName, generated, cfg, result, sourceRows, targetRows);

    Path out = ReportPaths.htmlPath(usecaseFileName, generated);
    Files.createDirectories(out.getParent());
    Files.writeString(out, html, StandardCharsets.UTF_8);
    return out;
  }

  /**
   * フェーズ1: ダミーデータでHTMLを生成（残してOK）
   */
  public static Path writeDummy(String usecaseFileName) throws IOException {
    String generated = ReportPaths.nowTimestamp();

    String template = loadTemplate();
    String html = template
        .replace("{{USECASE}}", escapeHtml(usecaseFileName))
        .replace("{{GENERATED}}", escapeHtml(generated))
        .replace("{{SOURCE_ROWS}}", "0")
        .replace("{{TARGET_ROWS}}", "0")
        .replace("{{DIFF_ROWS}}", "0")
        .replace("{{ONLY_IN_SOURCE_COUNT}}", "0")
        .replace("{{ONLY_IN_TARGET_COUNT}}", "0")
        .replace("{{DIFFERENT_COUNT}}", "0")
        .replace("{{KEY_DUPLICATE_COUNT}}", "0")
        .replace("{{SOURCE_SQL}}", "")
        .replace("{{TARGET_SQL}}", "")
        .replace("{{KEY_DUPLICATE_TABLE}}", "<p>No duplicate keys found.</p>")
        .replace("{{DIFF_TABLE_ROWS}}", "")
        .replace("{{PROJECT_URL}}", escapeHtml(DEFAULT_PROJECT_URL))
        .replace("{{CONTACT_URL}}", escapeHtml(DEFAULT_CONTACT_URL));

    Path out = ReportPaths.htmlPath(usecaseFileName, generated);
    Files.createDirectories(out.getParent());
    Files.writeString(out, html, StandardCharsets.UTF_8);
    return out;
  }

  private static String loadTemplate() throws IOException {
    try (InputStream in = HtmlReportWriter.class.getResourceAsStream(TEMPLATE_RESOURCE)) {
      if (in == null) {
        throw new IOException("Report template not found in resources: " + TEMPLATE_RESOURCE);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static String render(String template,
                               String usecaseFileName,
                               String generated,
                               ZureConfig cfg,
                               DiffResult result,
                               int sourceRows,
                               int targetRows) {

    long onlyInSource = count(result, DiffType.ONLY_IN_SOURCE);
    long onlyInTarget = count(result, DiffType.ONLY_IN_TARGET);
    long different    = count(result, DiffType.DIFFERENT);
    long keyDuplicate = count(result, DiffType.KEY_DUPLICATE);

    long diffRows = countDistinctKeysExceptKeyDuplicate(result);

    String sourceSql = safe(cfg.source() != null ? cfg.source().query() : "");
    String targetSql = safe(cfg.target() != null ? cfg.target().query() : "");

    String sourceProduct = safeProduct(cfg, true);
    String targetProduct = safeProduct(cfg, false);

    String keyColumns = safe(joinKeys(cfg, true));
    String attrColumns = safe(joinAttributes(cfg, true)); // 表示用（source側基準でOK）

    String keyDupTable = buildKeyDuplicateTable(result.diffs());
    String diffRowsHtml = buildDiffTableRows(result.diffs());

    return template
        .replace("{{USECASE}}", escapeHtml(usecaseFileName))
        .replace("{{GENERATED}}", escapeHtml(generated))

        .replace("{{SOURCE_PRODUCT}}", escapeHtml(sourceProduct))
        .replace("{{TARGET_PRODUCT}}", escapeHtml(targetProduct))
        .replace("{{KEY_COLUMNS}}", escapeHtml(keyColumns))
        .replace("{{ATTRIBUTE_COLUMNS}}", escapeHtml(attrColumns))

        .replace("{{SOURCE_ROWS}}", String.valueOf(sourceRows))
        .replace("{{TARGET_ROWS}}", String.valueOf(targetRows))
        .replace("{{DIFF_ROWS}}", String.valueOf(diffRows))

        .replace("{{ONLY_IN_SOURCE_COUNT}}", String.valueOf(onlyInSource))
        .replace("{{ONLY_IN_TARGET_COUNT}}", String.valueOf(onlyInTarget))
        .replace("{{DIFFERENT_COUNT}}", String.valueOf(different))
        .replace("{{KEY_DUPLICATE_COUNT}}", String.valueOf(keyDuplicate))

        .replace("{{SOURCE_SQL}}", escapeHtml(sourceSql))
        .replace("{{TARGET_SQL}}", escapeHtml(targetSql))

        .replace("{{KEY_DUPLICATE_TABLE}}", keyDupTable)
        .replace("{{DIFF_TABLE_ROWS}}", diffRowsHtml)

        .replace("{{PROJECT_URL}}", escapeHtml(DEFAULT_PROJECT_URL))
        .replace("{{CONTACT_URL}}", escapeHtml(DEFAULT_CONTACT_URL));
  }

  private static long count(DiffResult r, DiffType t) {
    return r.diffs().stream().filter(d -> d.type() == t).count();
  }

  // DIFFERENT は属性ごとに複数行になるので、diff行数ではなく「キー単位」の概算を出す
  private static long countDistinctKeysExceptKeyDuplicate(DiffResult r) {
    return r.diffs().stream()
        .filter(d -> d.type() != DiffType.KEY_DUPLICATE)
        .map(Diff::key)
        .distinct()
        .count();
  }

  private static String buildKeyDuplicateTable(List<Diff> diffs) {
    List<Diff> dups = diffs.stream()
        .filter(d -> d.type() == DiffType.KEY_DUPLICATE)
        .collect(Collectors.toList());

    if (dups.isEmpty()) {
      return "<p>No duplicate keys found.</p>";
    }

    StringBuilder sb = new StringBuilder();
    sb.append("<table>");
    sb.append("<thead><tr>")
      .append("<th style=\"width:220px;\">Key</th>")
      .append("<th style=\"width:120px;\">Source Count</th>")
      .append("<th style=\"width:120px;\">Target Count</th>")
      .append("</tr></thead>");
    sb.append("<tbody>");

    for (Diff d : dups) {
      sb.append("<tr>")
        .append("<td>").append(escapeHtml(String.valueOf(d.key()))).append("</td>")
        .append("<td>").append(d.sourceCount() == null ? "" : d.sourceCount()).append("</td>")
        .append("<td>").append(d.targetCount() == null ? "" : d.targetCount()).append("</td>")
        .append("</tr>");
    }

    sb.append("</tbody></table>");
    return sb.toString();
  }

  private static String buildDiffTableRows(List<Diff> diffs) {
    if (diffs == null || diffs.isEmpty()) return "";

    StringBuilder sb = new StringBuilder();

    for (Diff d : diffs) {
      // KEY_DUPLICATE は別セクションに出すので Diffs からは除外（見やすさ優先）
      if (d.type() == DiffType.KEY_DUPLICATE) continue;

      sb.append("<tr>");
      sb.append("<td class=\"mono\">").append(escapeHtml(String.valueOf(d.key()))).append("</td>");
      sb.append("<td>").append(escapeHtml(d.type().name())).append("</td>");
      sb.append("<td class=\"mono\">").append(escapeHtml(nvl(d.attribute()))).append("</td>");
      sb.append("<td class=\"mono\">").append(escapeHtml(nvl(d.sourceValue()))).append("</td>");
      sb.append("<td class=\"mono\">").append(escapeHtml(nvl(d.targetValue()))).append("</td>");
      sb.append("</tr>");
    }

    return sb.toString();
  }

  private static String safeProduct(ZureConfig cfg, boolean source) {
    // いまは type だけ出す（接続情報は不要という方針）
    if (cfg == null) return "rdb";
    var ep = source ? cfg.source() : cfg.target();
    if (ep == null || ep.type() == null) return "rdb";
    return ep.type();
  }

  private static String joinKeys(ZureConfig cfg, boolean source) {
    if (cfg == null) return "";
    var ep = source ? cfg.source() : cfg.target();
    if (ep == null || ep.mapping() == null || ep.mapping().key() == null) return "";
    return String.join(", ", ep.mapping().key().keySet());
  }

  private static String joinAttributes(ZureConfig cfg, boolean source) {
    if (cfg == null) return "";
    var ep = source ? cfg.source() : cfg.target();
    if (ep == null || ep.mapping() == null || ep.mapping().attributes() == null) return "";
    return String.join(", ", ep.mapping().attributes().keySet());
  }

  private static String nvl(String s) {
    return s == null ? "" : s;
  }

  private static String safe(String s) {
    return s == null ? "" : s;
  }

  private static String escapeHtml(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
  }
}
