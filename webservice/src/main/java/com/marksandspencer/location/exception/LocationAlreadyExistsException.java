package com.marksandspencer.location.exception;

/**
 * Created by b8280463 on 08/03/2017.
 */
public class LocationAlreadyExistsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public LocationAlreadyExistsException(final String message) {
        super(message);
    }
}
