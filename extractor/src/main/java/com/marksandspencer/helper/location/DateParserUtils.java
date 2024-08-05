package com.marksandspencer.helper.location;

import com.marksandspencer.utils.datetime.InstantUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Created by c2072347 on 09/08/2017.
 */
public class DateParserUtils {

    private static final  Logger logger = LoggerFactory.getLogger(DateParserUtils.class);

    private static final  String EXCEPTION = "Exception : {}";

    DateParserUtils() {
    }

    public static LocalDate formatDate(final String dateString) {
        if ( dateString == null) {
            return  null;
        } else if (StringUtils.equals(dateString, "00000000")) {
            return null;
        } else {
            try {
                return LocalDate.parse(dateString, DateTimeFormatter.BASIC_ISO_DATE);
            } catch (DateTimeParseException parseException) {
                logger.error(EXCEPTION, parseException.getMessage());
                return null;
            } catch (Exception exception) {
                logger.error(EXCEPTION, exception.getMessage());
                return null;
            }
        }
    }

    public static Instant formatDateTime(final String dateTimeString) {
        if ( dateTimeString == null) {
            return  null;
        } else if (StringUtils.equals(dateTimeString, "00000000")) {
            return null;
        } else {
            try {
                return InstantUtils.fromIsoDateTime(dateTimeString);
            } catch (DateTimeParseException parseException) {
                logger.error(EXCEPTION, parseException.getMessage());
                return null;
            } catch (Exception exception) {
                logger.error(EXCEPTION, exception.getMessage());
                return null;
            }
        }
    }

}

