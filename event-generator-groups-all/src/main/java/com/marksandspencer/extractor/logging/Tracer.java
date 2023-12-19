package com.marksandspencer.extractor.logging;

import org.slf4j.Logger;

public class Tracer {

    private static final String STARTING_PREFIX = "Starting: {}";

    private static final String FINISHED_PREFIX = "Finished: {}";

    private static final String FAILED_PREFIX = "Failed: {}";

    private static final String EXCEPTION = "Exception: {}";

    private final Logger logger;

    public Tracer(Logger logger) {
        this.logger = logger;
    }

    public void start(String message) {
        logger.info(STARTING_PREFIX, message);
    }

    public void debugStart(String message) {
        logger.debug(STARTING_PREFIX, message);
    }

    public void end(String message) {
        logger.info(FINISHED_PREFIX, message);
    }

    public void debugEnd(String message) {
        logger.debug(FINISHED_PREFIX, message);
    }

    public void failed(String message, Exception exception) {
        logger.error(FAILED_PREFIX + EXCEPTION, message, exception);
    }

}
