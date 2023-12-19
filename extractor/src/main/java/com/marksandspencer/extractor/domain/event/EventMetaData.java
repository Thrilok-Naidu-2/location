package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 07/04/2017.
 */
@JsonPropertyOrder(value =
                {"locationId",
                "changedAttributes",
                "eventMessage"})
@JsonClassDescription(value = "eventMetaData")
public class EventMetaData {
    @JsonProperty
    private String locationId;

    @JsonProperty
    private String eventMessage;

    @JsonProperty
    private Map<String, Object> changedAttributes = new HashMap<>();


    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getEventMessage() {
        return eventMessage;
    }

    public void setEventMessage(final String eventMessage) {
        this.eventMessage = eventMessage;
    }

    public Map<String, Object> getChangedAttributes() {
        return changedAttributes;
    }

    public void setChangedAttributes(final Map<String, Object> changedAttributes) {
        this.changedAttributes = changedAttributes;
    }
}
