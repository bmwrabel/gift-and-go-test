package com.example.gift_and_go_file_parser.service;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import com.example.gift_and_go_file_parser.model.EntryFile;
import com.example.gift_and_go_file_parser.model.TopSpeedResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@AllArgsConstructor
public class TopSpeedService {

    private final CsvService csvService;

    public TopSpeedResult getTopSpeedResult(final MultipartFile file) throws IOException {
        final var results = csvService.parseCsvFile(file);

        return getTopSpeedResult(results);
    }

    private TopSpeedResult getTopSpeedResult(final List<EntryFile> records) {
        return records.stream()
                .max(Comparator.comparing(EntryFile::getTopSpeed))
                .map(this::mapToTopSpeedResult)
                .orElseThrow(() -> new NoSuchElementException("No records found"));
    }

    private TopSpeedResult mapToTopSpeedResult(final EntryFile record) {
        return TopSpeedResult.builder()
                .name(record.getName())
                .transport(record.getTransport())
                .topSpeed(record.getTopSpeed())
                .build();
    }
}
