package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InputEvent {

    @JsonProperty("_id")
    private Id id;

    @JsonProperty("fullDocument")
    private FullDocument fullDocument;

    private DocumentKey documentKey;

    private ClusterTime clusterTime;

    public Id getId() {
        return id;
    }

    public void setId(Id id) {
        this.id = id;
    }

    public FullDocument getFullDocument() {
        return fullDocument;
    }

    public void setFullDocument(FullDocument fullDocument) {
        this.fullDocument = fullDocument;
    }

    public DocumentKey getDocumentKey() {
        return documentKey;
    }

    public void setDocumentKey(DocumentKey documentKey) {
        this.documentKey = documentKey;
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

        InputEvent that = (InputEvent) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(fullDocument, that.fullDocument)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(fullDocument)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "InputEvent{"
                + "id=" + id
                + ", fullDocument=" + fullDocument
                + '}';
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DocumentKey {
        @JsonProperty("id")
        private String id;

        public String getId() {
            return id;
        }

        public void setId(final String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            DocumentKey that = (DocumentKey) o;
            return new EqualsBuilder()
                    .append(id, that.id)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(id)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("id", id)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ClusterTime {
        @JsonProperty("$timestamp")
        private ClusterTimeStamp clusterTimeStamp;

        public ClusterTimeStamp getClusterTimeStamp() {
            return clusterTimeStamp;
        }

        public void setClusterTimeStamp(ClusterTimeStamp clusterTimeStamp) {
            this.clusterTimeStamp = clusterTimeStamp;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            ClusterTime that = (ClusterTime) o;
            return new EqualsBuilder()
                    .append(clusterTimeStamp, that.clusterTimeStamp)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(clusterTimeStamp)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("clusterTimeStamp", clusterTimeStamp)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ClusterTimeStamp {

        @JsonProperty("t")
        private long t;

        public long getT() {
            return t;
        }

        public void setT(long t) {
            this.t = t;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            ClusterTimeStamp that = (ClusterTimeStamp) o;
            return new EqualsBuilder()
                    .append(t, that.t)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(t)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("t", t)
                    .toString();
        }
    }
}
