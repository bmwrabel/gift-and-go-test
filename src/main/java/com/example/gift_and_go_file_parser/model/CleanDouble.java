package com.example.gift_and_go_file_parser.model;

import com.opencsv.bean.AbstractBeanField;

public class CleanDouble extends AbstractBeanField<Double, String> {

    @Override
    protected Double convert(final String value) {
        if (value == null) {
            return 0.0d;
        }
        final var cleaned = value
                .replace("\n", "")
                .replace(" n", "")
                .trim();
        return Double.parseDouble(cleaned);
    }
}
