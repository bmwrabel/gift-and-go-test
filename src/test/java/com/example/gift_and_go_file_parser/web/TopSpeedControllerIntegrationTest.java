package com.example.gift_and_go_file_parser.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.gift_and_go_file_parser.exception.handler.RestError;
import com.example.gift_and_go_file_parser.exception.handler.RestErrorResponse;
import com.example.gift_and_go_file_parser.model.TopSpeedResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TopSpeedControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturn400WithValidationErrors() throws Exception {
        final var csvContent = """
                550e8400-e29b-41d4-a716-446655440000|1X1D14|John Doe|Likes cars|Car|100.0|150.0
                550e8400-e29b-41d4-a716-446655440001|invalid|SingleName|Likes bikes|Bike|0.0|600.0
                550e8400-e29b-41d4-a716-446655440002|2X2D15|Jane Smith|Likes trains|Train|80.0|120.0
                """;

        final var file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );

        final var result = mockMvc.perform(multipart("/api/top-speed")
                                                   .file(file))
                .andExpect(status().isBadRequest())
                .andReturn();

        final var responseBody = result.getResponse().getContentAsString();
        final var errorResponse = objectMapper.readValue(responseBody, RestErrorResponse.class);

        assertThat(errorResponse.getMessage()).contains("CSV validation failed");
        assertThat(errorResponse.getMessage()).contains("1 invalid record");

        assertThat(errorResponse.getErrors().size()).isGreaterThanOrEqualTo(3);

        final var fieldNames = errorResponse.getErrors().stream()
                .map(RestError::getField)
                .distinct()
                .toList();

        assertThat(fieldNames).contains("id", "name", "avgSpeed");
    }

    @Test
    void shouldReturn400WhenFileIsEmpty() throws Exception {
        final var file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                new byte[0]
        );

        final var result = mockMvc.perform(multipart("/api/top-speed")
                                                   .file(file))
                .andExpect(status().isBadRequest())
                .andReturn();

        final var responseBody = result.getResponse().getContentAsString();
        final var errorResponse = objectMapper.readValue(responseBody, RestErrorResponse.class);

        assertThat(errorResponse.getMessage()).isEqualTo("File is empty");
    }

    @Test
    void shouldReturn200WhenAllRecordsValid() throws Exception {
        final var csvContent = """
                550e8400-e29b-41d4-a716-446655440000|1X1D14|John Doe|Likes cars|Car|100.0|150.0
                550e8400-e29b-41d4-a716-446655440001|2X2D15|Jane Smith|Likes bikes|Bike|80.0|120.0
                """;

        final var file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );

        final var result = mockMvc.perform(multipart("/api/top-speed")
                                                   .file(file))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"OutcomeFile.json\""))
                .andReturn();

        final var responseBody = result.getResponse().getContentAsString();
        final var topSpeedResult = objectMapper.readValue(responseBody, TopSpeedResult.class);

        assertThat(topSpeedResult).isNotNull();
        assertThat(topSpeedResult.getName()).isNotNull().isNotEmpty();
        assertThat(topSpeedResult.getTransport()).isNotNull().isNotEmpty();
        assertThat(topSpeedResult.getTopSpeed()).isNotNull().isPositive();

        assertThat(topSpeedResult.getName()).isEqualTo("John Doe");
        assertThat(topSpeedResult.getTransport()).isEqualTo("Car");
        assertThat(topSpeedResult.getTopSpeed()).isEqualTo(150.0);
    }

    @Test
    void shouldReturnValidationErrorsForIdPattern() throws Exception {
        final var csvContent = """
                550e8400-e29b-41d4-a716-446655440000|wrongpattern|John Doe|Likes cars|Car|100.0|150.0
                """;

        final var file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );

        final var result = mockMvc.perform(multipart("/api/top-speed")
                                                   .file(file))
                .andExpect(status().isBadRequest())
                .andReturn();

        final var responseBody = result.getResponse().getContentAsString();
        final var errorResponse = objectMapper.readValue(responseBody, RestErrorResponse.class);

        assertThat(errorResponse.getErrors()).hasSize(1);
        assertThat(errorResponse.getErrors().get(0).getField()).isEqualTo("id");
        assertThat(errorResponse.getErrors().get(0).getMessage()).contains("pattern");
    }

    @Test
    void shouldReturnValidationErrorsForNamePattern() throws Exception {
        final var csvContent = """
                550e8400-e29b-41d4-a716-446655440000|1X1D14|JohnDoe|Likes cars|Car|100.0|150.0
                """;

        final var file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );

        final var result = mockMvc.perform(multipart("/api/top-speed")
                                                   .file(file))
                .andExpect(status().isBadRequest())
                .andReturn();

        final var responseBody = result.getResponse().getContentAsString();
        final var errorResponse = objectMapper.readValue(responseBody, RestErrorResponse.class);

        assertThat(errorResponse.getErrors()).hasSize(1);
        assertThat(errorResponse.getErrors().get(0).getField()).isEqualTo("name");
        assertThat(errorResponse.getErrors().get(0).getMessage()).contains("first name and last name");
    }

    @Test
    void shouldReturnValidationErrorsForSpeedConstraints() throws Exception {
        final var csvContent = """
                550e8400-e29b-41d4-a716-446655440000|1X1D14|John Doe|Likes cars|Car|0.0|501.0
                """;

        final var file = new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );

        final var result = mockMvc.perform(multipart("/api/top-speed")
                                                   .file(file))
                .andExpect(status().isBadRequest())
                .andReturn();

        final var responseBody = result.getResponse().getContentAsString();
        final var errorResponse = objectMapper.readValue(responseBody, RestErrorResponse.class);

        assertThat(errorResponse.getErrors()).hasSize(2);

        final var fieldNames = errorResponse.getErrors().stream()
                .map(RestError::getField)
                .toList();

        assertThat(fieldNames).containsExactlyInAnyOrder("avgSpeed", "topSpeed");
    }
}
