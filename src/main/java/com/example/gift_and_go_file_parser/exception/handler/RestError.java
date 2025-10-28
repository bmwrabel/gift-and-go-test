package com.example.gift_and_go_file_parser.exception.handler;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class RestError {

    String field;
    String message;
}
