package com.jumbotail.shipping.exception;

/**
 * Thrown when an API request contains invalid or missing parameters,
 * such as an unsupported delivery speed or product–seller mismatch.
 */
public class InvalidParameterException extends RuntimeException {

    public InvalidParameterException(String message) {
        super(message);
    }
}
