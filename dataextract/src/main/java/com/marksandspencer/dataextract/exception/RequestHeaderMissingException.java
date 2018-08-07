package com.marksandspencer.dataextract.exception;

public class RequestHeaderMissingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RequestHeaderMissingException(final String message) {
        super(message);
    }
}
