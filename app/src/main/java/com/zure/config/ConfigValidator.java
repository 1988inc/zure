package com.zure.config;

import com.zure.config.model.EndpointConfig;
import com.zure.config.model.MappingConfig;
import com.zure.config.model.ZureConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ConfigValidator {
  private ConfigValidator() {}

  public static List<String> validate(ZureConfig cfg) {
    List<String> errors = new ArrayList<>();

    if (cfg == null) {
      errors.add("config is null");
      return errors;
    }

    // zure
    if (cfg.zure() == null || isBlank(cfg.zure().name())) {
      errors.add("zure.name is required");
    }

    // endpoints
    validateEndpoint(errors, "source", cfg.source());
    validateEndpoint(errors, "target", cfg.target());

    // mapping IF一致（最低限）
    if (cfg.source() != null && cfg.target() != null
        && cfg.source().mapping() != null && cfg.target().mapping() != null) {

      Map<String, String> sKey = nullSafe(cfg.source().mapping().key());
      Map<String, String> tKey = nullSafe(cfg.target().mapping().key());
      if (!sKey.keySet().equals(tKey.keySet())) {
        errors.add("mapping.key logical names must match between source and target: "
            + "source=" + sKey.keySet() + ", target=" + tKey.keySet());
      }

      Map<String, String> sAttr = nullSafe(cfg.source().mapping().attributes());
      Map<String, String> tAttr = nullSafe(cfg.target().mapping().attributes());
      if (!sAttr.keySet().equals(tAttr.keySet())) {
        errors.add("mapping.attributes logical names must match between source and target: "
            + "source=" + sAttr.keySet() + ", target=" + tAttr.keySet());
      }
    }

		if (cfg.compare() != null && cfg.compare().on_duplicate_key() != null) {
			String v = cfg.compare().on_duplicate_key().trim().toLowerCase();
			if (!v.equals("error") && !v.equals("report")) {
				errors.add("compare.on_duplicate_key must be 'error' or 'report' (actual: " + cfg.compare().on_duplicate_key() + ")");
			}
		}

    return errors;
  }

  private static void validateEndpoint(List<String> errors, String name, EndpointConfig ep) {
    if (ep == null) {
      errors.add(name + " is required");
      return;
    }
    if (isBlank(ep.type())) {
      errors.add(name + ".type is required");
    }

    // フェーズ1前提（rdbのみ）
    if (!isBlank(ep.type()) && !"rdb".equalsIgnoreCase(ep.type())) {
      errors.add(name + ".type must be 'rdb' in phase 1 (actual: " + ep.type() + ")");
    }

    // connection（rdbなら必須）
    if (ep.connection() == null) {
      errors.add(name + ".connection is required for rdb");
    } else {
      if (isBlank(ep.connection().url())) errors.add(name + ".connection.url is required");
      // driver/user/passwordは「今は必須にしない」でもOK。必要になったら追加。
    }

    if (isBlank(ep.query())) {
      errors.add(name + ".query is required");
    }

    // mapping
    MappingConfig m = ep.mapping();
    if (m == null) {
      errors.add(name + ".mapping is required");
      return;
    }
    if (nullSafe(m.key()).isEmpty()) {
      errors.add(name + ".mapping.key must have at least 1 entry");
    }
    if (nullSafe(m.attributes()).isEmpty()) {
      errors.add(name + ".mapping.attributes must have at least 1 entry");
    }
  }

  private static boolean isBlank(String s) {
    return s == null || s.trim().isEmpty();
  }

  private static Map<String, String> nullSafe(Map<String, String> m) {
    return m == null ? Map.of() : m;
  }
}
