package com.marksandspencer.extractor.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.List;


public class Log {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public String logTuples(String... keysAndValues) {
		String log = null;
		try {
			log = mapTuples(Arrays.asList(keysAndValues));
		} catch (Exception exp) {
			logger.error(exp.getMessage());
		}
		return log;
	}

	private String mapTuples(List<String> keysAndValues) {
		int length = keysAndValues.size();
		if (length % 2 != 0) {
			throw new RuntimeException("mapTuples() must be called with key/value pairs");
		}
		for (int i = 0; i < length; i += 2) {
			MDC.put(keysAndValues.get(i), keysAndValues.get(i + 1));
		}
		String dashboardName = MDC.get("Card");
		dashboardName = dashboardName == null ? "Default Dashboard" : dashboardName;

		MDC.remove("Card");
		logger.info(dashboardName);
		for (int i = 0; i < length; i += 2) {
			MDC.remove(keysAndValues.get(i));
		}
		return dashboardName;
	}
}
