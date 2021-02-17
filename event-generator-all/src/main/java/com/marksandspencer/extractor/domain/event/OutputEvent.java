package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

public class OutputEvent {

    @JsonProperty
    private Location data;

    @JsonProperty
    private String dataContentType;

    @JsonProperty
    private String id;

    @JsonProperty
    private String source;

    @JsonProperty
    private String specVersion;

    @JsonProperty
    private String subject;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant time;

    @JsonProperty
    private String idoc;

    @JsonProperty
    private String type;

    public Location getData() {
        return data;
    }

    public void setData(Location data) {
        this.data = data;
    }

    public String getDataContentType() {
        return dataContentType;
    }

    public void setDataContentType(String dataContentType) {
        this.dataContentType = dataContentType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSpecVersion() {
        return specVersion;
    }

    public void setSpecVersion(String specVersion) {
        this.specVersion = specVersion;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Instant getTime() {
        return time;
    }

    public void setTime(Instant time) {
        this.time = time;
    }

    public String getIdoc() {
        return idoc;
    }

    public void setIdoc(String idoc) {
        this.idoc = idoc;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        OutputEvent that = (OutputEvent) o;

        return new EqualsBuilder()
                .append(data, that.data)
                .append(dataContentType, that.dataContentType)
                .append(id, that.id)
                .append(source, that.source)
                .append(specVersion, that.specVersion)
                .append(subject, that.subject)
                .append(time, that.time)
                .append(idoc, that.idoc)
                .append(type, that.type)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(data)
                .append(dataContentType)
                .append(id)
                .append(source)
                .append(specVersion)
                .append(subject)
                .append(time)
                .append(idoc)
                .append(type)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "OutputEvent{"
                + "data=" + data
                + ", dataContentType='" + dataContentType + '\''
                + ", id='" + id + '\''
                + ", source='" + source + '\''
                + ", specVersion='" + specVersion + '\''
                + ", subject='" + subject + '\''
                + ", time=" + time
                + ", idoc='" + idoc + '\''
                + ", type='" + type + '\''
                + '}';
    }
}
