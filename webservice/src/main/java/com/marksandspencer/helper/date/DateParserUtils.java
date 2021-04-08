package com.marksandspencer.helper.date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class DateParserUtils {

    private static final Logger logger = LoggerFactory.getLogger(DateParserUtils.class);

    public static LocalDate formatDate(final String dateString) {
        if ( dateString == null) {
            return  null;
        } else if (StringUtils.equals(dateString, "00000000000000")) {
            return null;
        } else {
            try {
                return LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException parseException) {
                logger.error("Exception :" + parseException.getMessage());
                return null;
            } catch (Exception exception) {
                logger.error("Exception :" + exception.getMessage());
                return null;
            }
        }
    }


}

