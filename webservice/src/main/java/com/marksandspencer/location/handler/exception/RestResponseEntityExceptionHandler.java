package com.marksandspencer.location.handler.exception;



import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@ExceptionHandler(LocationAlreadyExistsException.class)
	public ResponseEntity<MessageResponse> locationAlreadyExistsExceptionHandler(final LocationAlreadyExistsException ex) {

		UUID uuid = UUID.randomUUID();

		logger.error("Error Reference: " + uuid, ex);

		return new ResponseEntity<>(new MessageResponse(uuid + ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoLocationFoundException.class)
	public ResponseEntity<MessageResponse> noLocationFoundExceptionHandler(final NoLocationFoundException ex) {

		String errorRef = "Error Reference: " + UUID.randomUUID();

		logger.error(errorRef, ex);

		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + "  :  " + errorRef), HttpStatus.NOT_FOUND);
	}


}

