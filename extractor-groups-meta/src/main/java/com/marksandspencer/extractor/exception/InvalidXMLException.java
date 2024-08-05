package com.marksandspencer.extractor.exception;

public class InvalidXMLException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidXMLException(final String message) {
        super(message);
    }
}
