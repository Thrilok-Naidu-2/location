package com.marksandspencer.location.exception;


public class NoLocationTimesFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoLocationTimesFoundException(final String message) {
        super(message);
    }
}
