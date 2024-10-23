package com.marksandspencer.location.handler.exception;

import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.InvalidParameterException;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.exception.NoSapSiteCodeFoundException;
import com.marksandspencer.location.exception.ValidationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    private final String stringLiteral = "  :  ";

    HttpHeaders headers = new HttpHeaders();

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + stringLiteral + errorRef), httpHeaders, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(LocationAlreadyExistsException.class)
    public ResponseEntity<MessageResponse> locationAlreadyExistsExceptionHandler(final LocationAlreadyExistsException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoLocationFoundException.class)
    public ResponseEntity<MessageResponse> noLocationFoundExceptionHandler(final NoLocationFoundException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoLocationTimesFoundException.class)
    public ResponseEntity<MessageResponse> noLocationTimesFoundExceptionHandler(final NoLocationTimesFoundException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoSapSiteCodeFoundException.class)
    public ResponseEntity<MessageResponse> noSapSiteCodeFoundExceptionHandler(final NoSapSiteCodeFoundException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<MessageResponse> invalidParameterExceptionHandler(final InvalidParameterException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<MessageResponse> validationExceptionHandler(final ValidationException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String errorRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + errorRef), httpHeaders, HttpStatus.BAD_REQUEST);
    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        logger.error(errorRef, ex);
        return errorRef;
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
        }
        String errorRef = logError(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        return new ResponseEntity<>(new MessageResponse(httpStatus.getReasonPhrase() + stringLiteral + errorRef), httpHeaders, status);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + infoRef), httpHeaders, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + infoRef), httpHeaders, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + stringLiteral + infoRef), httpHeaders, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        HashMap<String, String> response = new HashMap<>();
        response.put("timestamp", String.valueOf(Instant.now().toEpochMilli()));
        response.put("status", "404");
        response.put("message", "");
        response.put("error", "Not Found");
        response.put("path", ex.getRequestURL());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(response, httpHeaders, HttpStatus.NOT_FOUND);
    }

    private String logInfo(Exception ex) {
        String infoRef = "Error Reference: " + UUID.randomUUID();
        //purposefully skipping this endpoint exception as its from prometheus which we don't use anymore
        if (!ex.getMessage().contains("No endpoint GET /metrics")) {
            logger.info(infoRef, ex);
        }
        return infoRef;
    }


}

