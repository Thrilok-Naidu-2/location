package com.marksandspencer.location.exception;

/**
 * Created by b8280463 on 08/03/2017.
 */
public class NoSapSiteCodeFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoSapSiteCodeFoundException(final String message) {
        super(message);
    }
}
