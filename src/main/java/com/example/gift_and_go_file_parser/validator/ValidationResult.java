package com.example.gift_and_go_file_parser.validator;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;

public record ValidationResult<T>(T record, Set<ConstraintViolation<T>> violations) {

    public boolean isValid() {
        return violations.isEmpty();
    }

    public List<FieldError> getFieldErrors() {
        return violations.stream()
                .map(violation -> new FieldError(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                ))
                .toList();
    }
}
