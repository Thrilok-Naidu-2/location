package com.marksandspencer.location.exception;

/**
 * Created by b8280463 on 08/03/2017.
 */
public class NoLocationFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoLocationFoundException(final String message) {
        super(message);
    }
}
