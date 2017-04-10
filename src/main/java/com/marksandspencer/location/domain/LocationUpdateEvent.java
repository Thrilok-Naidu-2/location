package com.marksandspencer.location.domain;


import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Created by c2072347 on 07/04/2017.
 */
public class LocationUpdateEvent {

    @JsonProperty
    private String eventType;

    @JsonProperty
    private String eventTime;

    @JsonProperty
    private String eventHash;

    private EventMetaData eventMetaData;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(final String eventType) {
        this.eventType = eventType;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(final String eventTime) {
        this.eventTime = eventTime;
    }

    public String getEventHash() {
        return eventHash;
    }

    public void setEventHash(final String eventHash) {
        this.eventHash = eventHash;
    }


    public EventMetaData getEventMetaData() {
        return eventMetaData;
    }

    public void setEventMetaData(final EventMetaData eventMetaData) {
        this.eventMetaData = eventMetaData;
    }
}


