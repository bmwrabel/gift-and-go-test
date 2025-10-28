package com.example.gift_and_go_file_parser.exception.handler;

import java.io.IOException;

import com.example.gift_and_go_file_parser.exception.ComplexValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
@Slf4j
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RestErrorResponse> handleNotFoundException(final IllegalArgumentException ex) {
        log.info("handleIllegalArgumentException", ex);
        return buildResponse(ex, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ComplexValidationException.class)
    public ResponseEntity<RestErrorResponse> handleComplexValidationException(final ComplexValidationException ex) {
        log.info("handleComplexValidationException: message={}, invalidRecordCount={}",
                ex.getMessage(), ex.getValidationErrors().size());

        final var restErrors = ex.getValidationErrors().stream()
                .flatMap(validationError -> validationError.errors().stream()
                        .map(fieldError -> RestError.builder()
                                .field(fieldError.field())
                                .message(fieldError.message())
                                .build()))
                .toList();

        log.debug("Returning {} validation errors to client", restErrors.size());

        final var response = RestErrorResponse.builder()
                .message(ex.getMessage())
                .errors(restErrors)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<RestErrorResponse> handleIOException(final IOException ex) {
        log.error("handleIOException", ex);
        return buildResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * This is the lowest precedence error handler, acts as a try-catch-all.
     **/
    @Order
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RestErrorResponse> handleException(final Exception ex) {
        log.error("handleException", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    protected <T> ResponseEntity<T> buildResponse(final HttpStatusCode statusCode) {
        final var status = HttpStatus.valueOf(statusCode.value());
        return buildResponse(status.getReasonPhrase(), status);
    }

    protected <T> ResponseEntity<T> buildResponse(final Exception ex, final HttpStatus status) {
        return buildResponse(ex.getMessage(), status);
    }

    protected <T> ResponseEntity<T> buildResponse(final String message, final HttpStatus status) {
        final var body = RestErrorResponse.builder()
                .message(message)
                .build();
        return new ResponseEntity<>((T) body, status);
    }
}
