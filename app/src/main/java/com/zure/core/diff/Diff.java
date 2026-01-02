package com.zure.core.diff;

import com.zure.core.domain.RecordKey;

public record Diff(
    RecordKey key,
    DiffType type,
    String attribute,
    String sourceValue,
    String targetValue,
    Integer sourceCount,
    Integer targetCount
) {
  // 既存呼び出しを壊さないための補助コンストラクタ
  public Diff(RecordKey key, DiffType type, String attribute, String sourceValue, String targetValue) {
    this(key, type, attribute, sourceValue, targetValue, null, null);
  }
}
