package com.example.gift_and_go_file_parser.validator;

import java.util.List;

import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class CsvValidator {

    private final Validator validator;

    public <T> ValidationResult<T> validate(final T record) {
        final var violations = validator.validate(record);
        return new ValidationResult<>(record, violations);
    }

    public <T> List<ValidationError<T>> validateAll(final List<T> records) {
        return records.stream()
                .map(this::validate)
                .filter(result -> !result.isValid())
                .map(result -> new ValidationError<>(result.record(), result.getFieldErrors()))
                .toList();
    }
}
