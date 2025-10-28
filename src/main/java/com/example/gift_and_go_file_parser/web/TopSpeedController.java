package com.example.gift_and_go_file_parser.web;

import java.io.IOException;

import com.example.gift_and_go_file_parser.service.TopSpeedService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api")
public class TopSpeedController {

    private final TopSpeedService topSpeedService;
    private final ObjectMapper objectMapper;
    private final static String OUTCOME_FILE_NAME = "OutcomeFile.json";

    @PostMapping(value = "/top-speed",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> uploadCsvFile(@RequestParam("file") final MultipartFile file) throws IOException {
        log.info("Received CSV file upload request: filename={}, size={} bytes",
                file.getOriginalFilename(), file.getSize());

        if (file.isEmpty()) {
            log.error("Rejected empty file upload: filename={}", file.getOriginalFilename());
            throw new IllegalArgumentException("File is empty");
        }

        log.debug("Processing CSV file: filename={}", file.getOriginalFilename());
        final var outcomeFile = topSpeedService.getTopSpeedResult(file);
        log.info("Successfully processed CSV file: filename={}, result={}",
                file.getOriginalFilename(), outcomeFile);

        final var jsonBytes = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(outcomeFile);
        final var body = new ByteArrayResource(jsonBytes);

        final var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDisposition(ContentDisposition.attachment().filename(OUTCOME_FILE_NAME).build());
        headers.setContentLength(jsonBytes.length);

        return ResponseEntity.ok().headers(headers).body(body);
    }
}
