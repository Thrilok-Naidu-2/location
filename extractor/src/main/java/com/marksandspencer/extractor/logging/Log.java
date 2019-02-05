package com.marksandspencer.extractor.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;


public class Log {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public String logTuples(String... keysAndValues) {
		String log = null;
		try {
			log = mapTuples(Arrays.asList(keysAndValues));
			logger.info(log);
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
		String logStatement = "";
		for (int i = 0; i < length; i += 2) {
			logStatement = keysAndValues.get(i) + ":" + keysAndValues.get(i + 1) + ";  " + logStatement;
		}
		return logStatement;
	}
}
