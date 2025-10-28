package com.example.gift_and_go_file_parser.exception;

import java.util.List;

import com.example.gift_and_go_file_parser.validator.ValidationError;
import lombok.Getter;

@Getter
public class ComplexValidationException extends RuntimeException {

    private final List<? extends ValidationError<?>> validationErrors;

    public ComplexValidationException(final String message, final List<? extends ValidationError<?>> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }

}