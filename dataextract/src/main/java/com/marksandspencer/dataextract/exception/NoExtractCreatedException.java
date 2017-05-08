package com.marksandspencer.dataextract.exception;

import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Created by b8569616_Sachin_Shetty on 22/04/2017.
 */

public class NoExtractCreatedException extends RuntimeException {
    public NoExtractCreatedException(String message) {super(message);}
}
