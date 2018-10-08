package com.marksandspencer.extractor.domain.wrapper;

import com.marksandspencer.extractor.domain.common.GroupIdTime;

import java.util.List;

public class GlnLocationGroupMessage {

    private String gln;

    private List<LocationGroupMessage> locationGroupMessageList;

    private List<GroupIdTime> deletedGroupIdTimeList;

    private List<GroupIdTime> createdGroupIdTimeList;

    private CrudOperation operation;

    private List<String> offsets;

    public GlnLocationGroupMessage() {

    }

    public String getGln() {
        return gln;
    }

    public void setGln(String gln) {
        this.gln = gln;
    }

    public List<LocationGroupMessage> getLocationGroupMessageList() {
        return locationGroupMessageList;
    }

    public void setLocationGroupMessageList(List<LocationGroupMessage> locationGroupMessageList) {
        this.locationGroupMessageList = locationGroupMessageList;
    }

    public List<GroupIdTime> getDeletedGroupIdTimeList() {
        return deletedGroupIdTimeList;
    }

    public void setDeletedGroupIdTimeList(List<GroupIdTime> deletedGroupIdTimeList) {
        this.deletedGroupIdTimeList = deletedGroupIdTimeList;
    }

    public List<GroupIdTime> getCreatedGroupIdTimeList() {
        return createdGroupIdTimeList;
    }

    public void setCreatedGroupIdTimeList(List<GroupIdTime> createdGroupIdTimeList) {
        this.createdGroupIdTimeList = createdGroupIdTimeList;
    }

    public CrudOperation getOperation() {
        return operation;
    }

    public void setOperation(CrudOperation operation) {
        this.operation = operation;
    }

    public List<String> getOffsets() {
        return offsets;
    }

    public void setOffsets(List<String> offsets) {
        this.offsets = offsets;
    }
}
