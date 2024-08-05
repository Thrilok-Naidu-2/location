package com.marksandspencer.extractor.excption;

public class InvalidXMLException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidXMLException(final String message) {
        super(message);
    }
}
