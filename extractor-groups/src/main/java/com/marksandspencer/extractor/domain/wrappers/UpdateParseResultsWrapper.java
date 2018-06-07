package com.marksandspencer.extractor.domain.wrappers;

import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.persistence.LocationsGroups;

import java.util.ArrayList;
import java.util.List;

public class UpdateParseResultsWrapper {

    private List<LocationGroup> locationGroupList;

    private List<LocationsGroups> locationsGroupsList;

    public UpdateParseResultsWrapper() {
        locationGroupList = new ArrayList<>();
        locationsGroupsList = new ArrayList<>();
    }

    public List<LocationGroup> getLocationGroupList() {
        return locationGroupList;
    }

    public List<LocationsGroups> getLocationsGroupsList() {
        return locationsGroupsList;
    }
}
