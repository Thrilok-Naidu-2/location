package com.marksandspencer.extractor.exception;

public class MessageValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MessageValidationException(final String message) {
        super(message);
    }
}