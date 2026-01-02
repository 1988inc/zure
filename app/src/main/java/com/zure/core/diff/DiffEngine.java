package com.zure.core.diff;

import com.zure.core.domain.LogicalRecord;
import com.zure.core.domain.RecordKey;

import java.util.*;

public final class DiffEngine {

  public DiffResult diff(List<LogicalRecord> source, List<LogicalRecord> target, boolean reportDuplicate) {

    Map<RecordKey, List<LogicalRecord>> src = indexMulti(source);
    Map<RecordKey, List<LogicalRecord>> tgt = indexMulti(target);

    Set<RecordKey> all = new HashSet<>();
    all.addAll(src.keySet());
    all.addAll(tgt.keySet());

    List<Diff> diffs = new ArrayList<>();

    for (RecordKey k : all) {
      List<LogicalRecord> sList = src.getOrDefault(k, List.of());
      List<LogicalRecord> tList = tgt.getOrDefault(k, List.of());

      boolean sDup = sList.size() > 1;
      boolean tDup = tList.size() > 1;

      if (sDup || tDup) {
        if (!reportDuplicate) {
          // デフォルト仕様：重複はエラー停止
          String side = sDup ? "source" : "target";
          throw new IllegalStateException("KEY_DUPLICATE detected in " + side + ": key=" + k);
        }
        // reportモード：Diffに積んで、そのキーは比較しない
        diffs.add(new Diff(k, DiffType.KEY_DUPLICATE, null, null, null, sList.size(), tList.size()));
        continue;
      }

      LogicalRecord s = sList.isEmpty() ? null : sList.get(0);
      LogicalRecord t = tList.isEmpty() ? null : tList.get(0);

      if (s == null && t != null) {
        diffs.add(new Diff(k, DiffType.ONLY_IN_TARGET, null, null, null));
        continue;
      }
      if (s != null && t == null) {
        diffs.add(new Diff(k, DiffType.ONLY_IN_SOURCE, null, null, null));
        continue;
      }

      // DIFFERENT（属性単位）
      Set<String> attrs = new HashSet<>();
      attrs.addAll(s.attributes().keySet());
      attrs.addAll(t.attributes().keySet());

      for (String a : attrs) {
        String sv = s.attributes().get(a);
        String tv = t.attributes().get(a);
        if (!Objects.equals(sv, tv)) {
          diffs.add(new Diff(k, DiffType.DIFFERENT, a, sv, tv));
        }
      }
    }

    return new DiffResult(diffs);
  }

  private Map<RecordKey, List<LogicalRecord>> indexMulti(List<LogicalRecord> list) {
    Map<RecordKey, List<LogicalRecord>> m = new HashMap<>();
    for (LogicalRecord r : list) {
      m.computeIfAbsent(r.key(), k -> new ArrayList<>()).add(r);
    }
    return m;
  }
}
