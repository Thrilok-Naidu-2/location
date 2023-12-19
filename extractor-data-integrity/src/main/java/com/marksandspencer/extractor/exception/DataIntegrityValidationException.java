package com.marksandspencer.extractor.exception;

public class DataIntegrityValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataIntegrityValidationException(final String message) {
        super(message);
    }
}
