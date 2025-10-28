package com.example.gift_and_go_file_parser.exception.handler;

import java.util.List;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class RestErrorResponse {

    String message;
    @Builder.Default List<RestError> errors = List.of();
}
