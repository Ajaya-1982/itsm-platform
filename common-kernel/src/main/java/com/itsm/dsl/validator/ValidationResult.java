package com.itsm.dsl.validator;

import java.util.Collections;
import java.util.List;

public record ValidationResult(boolean valid, List<ValidationError> errors) {

    public static ValidationResult success() {
        return new ValidationResult(true, Collections.emptyList());
    }

    public static ValidationResult failure(List<ValidationError> errors) {
        return new ValidationResult(false, List.copyOf(errors));
    }

    public List<ValidationError> getErrors() {
        return errors.stream().filter(ValidationError::isError).toList();
    }

    public List<ValidationError> getWarnings() {
        return errors.stream().filter(e -> !e.isError()).toList();
    }
}
