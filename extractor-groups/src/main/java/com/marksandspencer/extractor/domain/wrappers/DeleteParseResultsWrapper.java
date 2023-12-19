package com.marksandspencer.extractor.domain.wrappers;

import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeleteParseResultsWrapper {

    private List<String> locationGroupMasterIdList;

    private Map<String, List<GlnLocationGroups.ParentGroup>> locationIdParentGroupMap;

    public DeleteParseResultsWrapper() {
        locationGroupMasterIdList = new ArrayList<>();
        locationIdParentGroupMap = new HashMap<>();
    }

    public List<String> getLocationGroupMasterIdList() {
        return locationGroupMasterIdList;
    }

    public Map<String, List<GlnLocationGroups.ParentGroup>> getLocationIdParentGroupMap() {
        return locationIdParentGroupMap;
    }
}
