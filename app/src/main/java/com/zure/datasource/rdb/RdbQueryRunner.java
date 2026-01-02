package com.zure.datasource.rdb;

import com.zure.config.model.EndpointConfig;
import com.zure.core.domain.LogicalRecord;
import com.zure.core.domain.RecordKey;
import com.zure.datasource.rdb.RdbQueryRunner;
import com.zure.core.domain.LogicalRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;

public final class RdbQueryRunner {
  private RdbQueryRunner() {}

  public static List<LogicalRecord> fetch(EndpointConfig ep) throws Exception {
    Objects.requireNonNull(ep, "endpoint");
    Objects.requireNonNull(ep.connection(), "connection");
    Objects.requireNonNull(ep.mapping(), "mapping");

    String url = ep.connection().url();
    String user = ep.connection().user();
    String pass = ep.connection().password(); // 今はenv展開なし方針でOK
    String sql = ep.query();

    if (url == null || url.isBlank()) throw new IllegalArgumentException("connection.url is blank");
    if (sql == null || sql.isBlank()) throw new IllegalArgumentException("query is blank");

    // JDBCは多くの場合URLから自動でドライバが選ばれる（jarがクラスパスにある前提）
    try (Connection con = DriverManager.getConnection(url, user, pass);
         Statement st = con.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

      // key / attributes の「論理名→取得列名」
      Map<String, String> keyMap = nullSafe(ep.mapping().key());
      Map<String, String> attrMap = nullSafe(ep.mapping().attributes());

      List<LogicalRecord> out = new ArrayList<>();

      while (rs.next()) {
        // RecordKey parts は YAML の記述順（LinkedHashMap）を尊重する
        List<String> keyParts = new ArrayList<>(keyMap.size());
        for (Map.Entry<String, String> e : keyMap.entrySet()) {
          String col = e.getValue();
          keyParts.add(getString(rs, col));
        }

        Map<String, String> attrs = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : attrMap.entrySet()) {
          String logicalName = e.getKey();
          String col = e.getValue();
          attrs.put(logicalName, getString(rs, col));
        }

        out.add(new LogicalRecord(new RecordKey(keyParts), attrs));
      }

      return out;
    }
  }

  private static String getString(ResultSet rs, String col) throws Exception {
    // 文字列比較方針：型は気にしない（DB側で整形してくる）
    String v = rs.getString(col);
    return v; // nullはそのままnullでOK（比較側で扱う）
  }

  private static Map<String, String> nullSafe(Map<String, String> m) {
    return m == null ? Map.of() : m;
  }
}
