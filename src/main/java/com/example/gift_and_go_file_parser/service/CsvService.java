package com.example.gift_and_go_file_parser.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.example.gift_and_go_file_parser.exception.ComplexValidationException;
import com.example.gift_and_go_file_parser.model.EntryFile;
import com.example.gift_and_go_file_parser.validator.CsvValidator;
import com.opencsv.bean.CsvToBeanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Component
@RequiredArgsConstructor
public class CsvService {

    private final CsvValidator csvValidator;

    @Value("${csv.validation.enabled}")
    private boolean validationEnabled;

    public List<EntryFile> parseCsvFile(final MultipartFile file) throws IOException {
        log.debug("Starting CSV parsing: filename={}, validationEnabled={}",
                  file.getOriginalFilename(), validationEnabled);

        try (final Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            final var csvToBean = new CsvToBeanBuilder<EntryFile>(reader)
                    .withType(EntryFile.class)
                    .withSeparator('|')
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .withSkipLines(0)
                    .build();

            log.debug("Parsing CSV records from file: {}", file.getOriginalFilename());
            final var rows = csvToBean.parse();
            log.info("Successfully parsed {} records from CSV file: {}",
                     rows.size(), file.getOriginalFilename());

            if (validationEnabled) {
                log.debug("Validating {} parsed records", rows.size());
                final var invalidRecords = csvValidator.validateAll(rows);

                if (!invalidRecords.isEmpty()) {
                    log.error("CSV validation failed: {} invalid record(s) found in file: {}",
                              invalidRecords.size(), file.getOriginalFilename());
                    throw new ComplexValidationException(
                            "CSV validation failed: " + invalidRecords.size() + " invalid record(s) found",
                            invalidRecords);
                }

                log.info("All {} records passed validation", rows.size());
            } else {
                log.debug("Validation is disabled, skipping validation step");
            }

            return rows;
        } catch (final IOException e) {
            log.error("Failed to parse CSV file: filename={}, error={}",
                      file.getOriginalFilename(), e.getMessage());
            throw new IOException("Failed to parse CSV file: " + e.getMessage(), e);
        }
    }
}
