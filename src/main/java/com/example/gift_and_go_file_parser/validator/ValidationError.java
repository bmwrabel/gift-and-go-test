package com.example.gift_and_go_file_parser.validator;

import java.util.List;

public record ValidationError<T>(T record, List<FieldError> errors) {
}