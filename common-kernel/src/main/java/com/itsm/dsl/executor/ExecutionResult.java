package com.itsm.dsl.executor;

import java.util.Collections;
import java.util.List;

public record ExecutionResult(boolean success, List<String> outputs, List<String> errors) {

    public static ExecutionResult success(List<String> outputs) {
        return new ExecutionResult(true, List.copyOf(outputs), Collections.emptyList());
    }

    public static ExecutionResult failure(List<String> errors) {
        return new ExecutionResult(false, Collections.emptyList(), List.copyOf(errors));
    }

    public boolean hasErrors() { return !success; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(success ? "SUCCESS\n" : "FAILED\n");
        outputs.forEach(o -> sb.append("  ✓ ").append(o).append("\n"));
        errors.forEach(e -> sb.append("  ✗ ").append(e).append("\n"));
        return sb.toString();
    }
}
