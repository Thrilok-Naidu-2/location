package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationIntegrityData;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class LocationMetaFactory {

	private static final String DEFAULT_LOCATION_ID = "5012068004376";

	/**
	 * Default Location.
	 *
	 * @return default mock location object
	 */
	public static Location getLocation() {
		return getLocation(DEFAULT_LOCATION_ID);
	}

	/**
	 * The fields of Location with mock data added in.
	 *
	 * @return mocked location object
	 */

	private static Location getLocation(final String locationId) {
		final Location location = new Location();
		location.setLocationId(locationId);
		location.setLastUpdatedSource(getFormattedTimestamp());
		return location;
	}

	private static Instant getFormattedTimestamp() {
		return Instant.now();
	}


	public static List<Location> getLocationIds() {
		final List<Location> locationIdList = new ArrayList<>();
		final Location location1 = new Location();
		final Location location2 = new Location();
		location1.setLocationId("5012068004376");
		location2.setLocationId("5012068004377");
		locationIdList.add(location1);
		locationIdList.add(location2);
		return locationIdList;
	}

	public static LocationIntegrityData getLocationIntegrityData() {
		final String fromDateStr = "28-05-2018";
		final String toDateStr = "29-05-2018";
		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);
		final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		presentInCSVnotInDB.add("5012068004376");
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		presentInDBnotInCSV.add("5012068004377");
		return new LocationIntegrityData(dateFrom, dateTo, presentInCSVnotInDB, presentInDBnotInCSV, "Completed");

	}

	public static LocationIntegrityData getLocationIntegrityDataStarted() {
		final String fromDateStr = "28-05-2018";
		final String toDateStr = "29-05-2018";
		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);
		final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		return new LocationIntegrityData(dateFrom, dateTo, presentInDBnotInCSV, presentInCSVnotInDB, "Started");

	}

}
