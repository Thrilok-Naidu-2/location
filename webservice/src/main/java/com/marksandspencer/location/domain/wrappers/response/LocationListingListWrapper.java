package com.marksandspencer.location.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.location.domain.LocationListing;
import org.springframework.data.domain.PageImpl;


/**
 * This is a class to create a list of LocationListing objects.
 * Wrappers are used to be able to return XML.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "listing"
        })
@JsonRootName(value = "locations")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("locations")
public class LocationListingListWrapper {

    @JsonProperty("listing")
    private PageImpl<LocationListing> listing;

    public LocationListingListWrapper() {
    }

    public LocationListingListWrapper(final PageImpl<LocationListing> listing) {
        this.listing = listing;
    }

    public PageImpl<LocationListing> getListing() {
        return listing;
    }

    public void setListing(final PageImpl<LocationListing> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return "LocationListingListWrapper{"
                + "listing="
                + listing.toString()
                + '}';
    }
}
