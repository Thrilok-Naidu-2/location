package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.ClusterTime;
import com.marksandspencer.extractor.domain.Id;

import java.util.Objects;

@JsonPropertyOrder({
        "id",
        "clusterTime",
        "fullDocument"
        })
public class RawLocationTimesEvent {

    @JsonProperty("_id")
    @JsonPropertyDescription("id")
    private Id id;

    @JsonProperty("clusterTime")
    private ClusterTime clusterTime;

    @JsonProperty("fullDocument")
    @JsonPropertyDescription("mongo document")
    private LocationTimes locationTimes;


    public LocationTimes getLocationTimes() {
        return locationTimes;
    }

    public void setLocationTimes(LocationTimes locationTimes) {
        this.locationTimes = locationTimes;
    }

    public Id getId() {
        return id;
    }

    public void setId(Id id) {
        this.id = id;
    }

    public ClusterTime getClusterTime() {
        return clusterTime;
    }

    public void setClusterTime(ClusterTime clusterTime) {
        this.clusterTime = clusterTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RawLocationTimesEvent that = (RawLocationTimesEvent) o;
        return Objects.equals(id, that.id)
                && Objects.equals(clusterTime, that.clusterTime)
                && Objects.equals(locationTimes, that.locationTimes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clusterTime, locationTimes);
    }

    @Override
    public String toString() {
        return "RawLocationTimesEvent{"
                + "id=" + id
                + ", clusterTime=" + clusterTime
                + ", locationTimes=" + locationTimes
                + '}';
    }
}
