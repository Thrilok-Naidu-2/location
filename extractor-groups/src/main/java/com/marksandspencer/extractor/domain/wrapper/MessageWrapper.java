package com.marksandspencer.extractor.domain.wrapper;

import java.util.ArrayList;
import java.util.List;

public class MessageWrapper {

    private List<LocationGroupMessage> locationGroupMessageList;

    private List<GlnLocationGroupMessage> glnLocationGroupMessageList;

    public MessageWrapper() {
        locationGroupMessageList = new ArrayList<>();
        glnLocationGroupMessageList = new ArrayList<>();
    }

    public List<LocationGroupMessage> getLocationGroupMessageList() {
        return locationGroupMessageList;
    }

    public void setLocationGroupMessageList(List<LocationGroupMessage> locationGroupMessageList) {
        this.locationGroupMessageList = locationGroupMessageList;
    }

    public List<GlnLocationGroupMessage> getGlnLocationGroupMessageList() {
        return glnLocationGroupMessageList;
    }

    public void setGlnLocationGroupMessageList(List<GlnLocationGroupMessage> glnLocationGroupMessageList) {
        this.glnLocationGroupMessageList = glnLocationGroupMessageList;
    }
}
