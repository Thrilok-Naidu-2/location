package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.marksandspencer.extractor.domain.event.Location;
import com.marksandspencer.extractor.utils.CustomLocalDateEpochDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;
import java.time.LocalDateTime;

public class OutputEvent {

    @JsonProperty
    private Location data;

    @JsonProperty
    private String datacontenttype;

    @JsonProperty
    private String id;

    @JsonProperty
    private String source;

    @JsonProperty
    private String specversion;

    @JsonProperty
    private String subject;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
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

    public String getDatacontenttype() {
        return datacontenttype;
    }

    public void setDatacontenttype(String datacontenttype) {
        this.datacontenttype = datacontenttype;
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

    public String getSpecversion() {
        return specversion;
    }

    public void setSpecversion(String specversion) {
        this.specversion = specversion;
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
                .append(datacontenttype, that.datacontenttype)
                .append(id, that.id)
                .append(source, that.source)
                .append(specversion, that.specversion)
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
                .append(datacontenttype)
                .append(id)
                .append(source)
                .append(specversion)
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
                + ", datacontenttype='" + datacontenttype + '\''
                + ", id='" + id + '\''
                + ", source='" + source + '\''
                + ", specversion='" + specversion + '\''
                + ", subject='" + subject + '\''
                + ", time=" + time
                + ", idoc='" + idoc + '\''
                + ", type='" + type + '\''
                + '}';
    }
}
