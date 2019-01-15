package com.marksandspencer.extractor.domain.wrappers;

import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;

import java.util.ArrayList;
import java.util.List;

public class UpdateParseResultsWrapper {

    private List<LocationGroup> locationGroupList;

    private List<GlnLocationGroups> glnLocationGroupsList;

    public UpdateParseResultsWrapper() {
        locationGroupList = new ArrayList<>();
        glnLocationGroupsList = new ArrayList<>();
    }

    public List<LocationGroup> getLocationGroupList() {
        return locationGroupList;
    }

    public List<GlnLocationGroups> getGlnLocationGroupsList() {
        return glnLocationGroupsList;
    }
}
