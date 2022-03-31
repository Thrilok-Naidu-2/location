package com.marksandspencer.extractor.handler.factory;

import com.marksandspencer.extractor.domain.kafka.FullDocument;
import com.marksandspencer.extractor.domain.kafka.Location;
import com.marksandspencer.utils.datetime.DateParserUtils;
import com.thoughtworks.xstream.converters.time.LocalDateTimeConverter;

import java.time.Instant;

public class LocationFactory {

    private static LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();

    private static final Instant LAST_UPDATED_SOURCE = convertStringToInstant("2017-02-17T14:24:13");

    /**
     * The fields of Location with mock data added.
     *
     * @return {@link Location}
     */
    public static FullDocument getLocation_001() {
        final FullDocument location = getLocation_001_Base();
        location.setLocationName("Donnington");
        location.setLastUpdatedSource(LAST_UPDATED_SOURCE);
        return location;
    }

    /**
     * The fields of Location with mock data Changed.
     *
     * @return {@link Location}
     */

    private static FullDocument getLocation_001_Base() {
        final FullDocument location = new FullDocument();
        location.setLocationId("5012068007704");
        return location;
    }

    private static Instant convertStringToInstant(final String timestamp) {
        return DateParserUtils.formatDateTime(timestamp);
    }


}
