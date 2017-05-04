package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Location;

public class LocationFactory {

    /**
	 * The fields of Location with mock data added.
     * @return {@link Location}
	 */
	public static Location getLocation_001() {
		final Location location = new Location();
		location.setLocationId("001");
		location.setLocationName("Donnington");
        location.setLocationType("Food - Hall");
		return location;
	}

    /**
     * The fields of Location with mock data Changed.
     * @return {@link Location}
     */
    public static Location getLocation_001_Changed() {
        final Location location = new Location();
        location.setLocationId("001");
        location.setLocationName("Donnington_CHanged");
        location.setLocationType("Food - Hall_Changed");
        return location;
    }


}
