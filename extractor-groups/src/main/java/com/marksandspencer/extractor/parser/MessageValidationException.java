package com.marksandspencer.extractor.parser;

public class MessageValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MessageValidationException(final String message) {
        super(message);
    }
}