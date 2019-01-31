package com.marksandspencer.extractor.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;


public class Log {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public String logTuples(String... keys_and_values) {
		String log = null;
		try{
			log = mapTuples(Arrays.asList(keys_and_values));
			logger.info(log);
		}catch (Exception exp){
			logger.error(exp.getMessage());
		}
		return log;
	}

	private String mapTuples(List<String> keys_and_values) {
		int length = keys_and_values.size();
		if (length % 2 != 0) {
			throw new RuntimeException("mapTuples() must be called with key/value pairs");
		}
		String logStatement = "";
		for (int i = 0; i < length; i += 2) {
			logStatement = keys_and_values.get(i) + ":" + keys_and_values.get(i + 1) + ";  " + logStatement;
		}
		return logStatement;
	}
}
