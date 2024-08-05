package com.marksandspencer.extractor.excption;

public class IDocProcessingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IDocProcessingException(final String message) {
        super(message);
    }
}
