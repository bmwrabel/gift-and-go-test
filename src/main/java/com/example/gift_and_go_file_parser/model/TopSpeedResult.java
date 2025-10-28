package com.example.gift_and_go_file_parser.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TopSpeedResult {

    String name;
    String transport;
    Double topSpeed;
}
