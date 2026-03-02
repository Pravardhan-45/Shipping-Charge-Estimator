package com.jumbotail.shipping.dto;

import java.time.LocalDateTime;

/**
 * Standard error response returned by the global exception handler.
 *
 * @param status    HTTP status code
 * @param error     HTTP status reason phrase
 * @param message   Human-readable error description
 * @param timestamp Time when the error occurred
 * @param path      Request URI that caused the error
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        String path) {
}
