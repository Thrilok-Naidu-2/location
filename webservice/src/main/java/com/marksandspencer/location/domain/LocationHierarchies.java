package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of the Location object.
 */
public class LocationHierarchies {

    @JsonProperty
    private LocationHierarchy locationHierarchy;

    public LocationHierarchy getLocationHierarchy() {
        return locationHierarchy;
    }

    public void setLocationHierarchy(final LocationHierarchy locationHierarchy) {
        this.locationHierarchy = locationHierarchy;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationHierarchies that = (LocationHierarchies) o;

        return getLocationHierarchy() != null ? getLocationHierarchy().equals(that.getLocationHierarchy()) : that.getLocationHierarchy() == null;
    }

    @Override
    public int hashCode() {
        return getLocationHierarchy() != null ? getLocationHierarchy().hashCode() : 0;
    }

    @Override
    public String toString() {
        return "LocationHierarchies{"
                + "locationHierarchy=" + locationHierarchy
                + '}';
    }
}
