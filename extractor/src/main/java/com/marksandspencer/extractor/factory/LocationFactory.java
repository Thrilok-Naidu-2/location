package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.marksandspencer.helper.location.DateParserUtils;

import java.time.Instant;


public class LocationFactory {
    private static LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();

    private static final Instant LAST_UPDATED_TIMESTAMP = convertStringToInstant("2017-02-17T14:24:13");

    private static final Instant LAST_UPDATED_TIMESTAMP_NEW = convertStringToInstant("2018-02-17T14:24:13");

    private static final Instant LAST_UPDATED_TIMESTAMP_OLD = convertStringToInstant("2016-02-17T14:24:13");

    /**
	 * The fields of Location with mock data added.
     * @return {@link Location}
	 */
	public static Location getLocation_001() {
		final Location location = getLocation_001_Base();
        location.setLocationName("Donnington");
        location.setLastUpdatedTimestamp(LAST_UPDATED_TIMESTAMP);
		return location;
	}

    /**
     * The fields of Location with mock data Changed.
     * @return {@link Location}
     */
    public static Location getLocation_001_Changed() {
        final Location location = getLocation_001_Base();
        location.setLocationName("Donnington_NEW");
        location.setLastUpdatedTimestamp(LAST_UPDATED_TIMESTAMP_NEW);
        return location;
    }

    public static Location getLocation_001_Old() {
        final Location location = getLocation_001_Base();
        location.setLocationName("Donnington_OLD");
        location.setLastUpdatedTimestamp(LAST_UPDATED_TIMESTAMP_OLD);
        return location;
    }

    private static Location getLocation_001_Base() {
        final Location location = new Location();
        location.setLocationId("001");
        return location;
    }

    private static Instant convertStringToInstant(final String timestamp) {
        return (Instant) DateParserUtils.formatDateTime(timestamp);
    }


}
