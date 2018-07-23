package com.marksandspencer.location.domain.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

/**
 * Used to make consistent response for json .
 */
@JsonRootName(value = "locationCount")
public class LocationCountResponse {

	/**
	 * The count.
	 */
	@JsonProperty

	private long count;

	public LocationCountResponse(final long count) {
		this.count = count;
	}

	@Override
	public String toString() {
		return "LocationCountResponse{"
				+ "count=" + count
				+ '}';
	}

	public long getCount() {
		return count;
	}

	public void setCount(final long count) {
		this.count = count;
	}
}
