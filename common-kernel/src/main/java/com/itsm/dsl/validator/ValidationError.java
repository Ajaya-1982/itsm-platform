package com.itsm.dsl.validator;

public record ValidationError(int line, int column, String message, String severity) {

    public static ValidationError error(int line, String message) {
        return new ValidationError(line, 0, message, "ERROR");
    }

    public static ValidationError warning(int line, String message) {
        return new ValidationError(line, 0, message, "WARNING");
    }

    public boolean isError() { return "ERROR".equals(severity); }
}
