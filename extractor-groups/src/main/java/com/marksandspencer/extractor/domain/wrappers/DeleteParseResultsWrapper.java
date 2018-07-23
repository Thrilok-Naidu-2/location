package com.marksandspencer.extractor.domain.wrappers;

import java.util.ArrayList;
import java.util.List;

public class DeleteParseResultsWrapper {

    private List<String> locationGroupMasterIdList;

    private List<String> locationIdList;

    public DeleteParseResultsWrapper() {
        locationGroupMasterIdList = new ArrayList<>();
        locationIdList = new ArrayList();
    }

    public List<String> getLocationGroupMasterIdList() {
        return locationGroupMasterIdList;
    }

    public List<String> getLocationIdList() {
        return locationIdList;
    }
}
