package com.marksandspencer.extractor.domain.wrapper;

import java.time.Instant;
import java.util.List;

public class GlnLocationGroupMessage {

    private String gln;

    private List<LocationGroupMessage> locationGroupMessageList;

    private Instant lastUpdatedSource;

    private CrudOperation operation;

    private List<String> offsets;

    public GlnLocationGroupMessage() {
        //Default Constructor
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

    public CrudOperation getOperation() {
        return operation;
    }

    public void setOperation(CrudOperation operation) {
        this.operation = operation;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public List<String> getOffsets() {
        return offsets;
    }

    public void setOffsets(List<String> offsets) {
        this.offsets = offsets;
    }
}
