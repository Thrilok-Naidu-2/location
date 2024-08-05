package com.marksandspencer.extractor.exception;

public class ParseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ParseException(final String message) {
        super(message);
    }
}