package com.marksandspencer.extractor.exception;

public class MarshallingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MarshallingException(final String message) {
        super(message);
    }
}