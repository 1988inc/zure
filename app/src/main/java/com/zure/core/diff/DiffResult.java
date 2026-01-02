package com.zure.core.diff;

import java.util.List;

public record DiffResult(List<Diff> diffs) {
	public long addCount() {
		return diffs.stream().filter(d -> d.type() == DiffType.ONLY_IN_TARGET).count();
	}
	public long deleteCount() {
		return diffs.stream().filter(d -> d.type() == DiffType.ONLY_IN_SOURCE).count();
	}
	public long changeCount() {
		return diffs.stream().filter(d -> d.type() == DiffType.DIFFERENT).count();
	}
	public long keyDuplicateCount() {
		return diffs.stream().filter(d -> d.type() == DiffType.KEY_DUPLICATE).count();
	}

}
