package com.marksandspencer.stack.domain.location;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.stack.domain.enums.LocationEnums;

public class Email {

    @JsonProperty
    private String emailAddress;

    @JsonProperty
    private LocationEnums.ContactLocationType emailType;

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(final String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public LocationEnums.ContactLocationType getEmailType() {
        return emailType;
    }

    public void setEmailType(final LocationEnums.ContactLocationType emailType) {
        this.emailType = emailType;
    }

    @Override
    public String toString() {
        return "Email{"
                + "emailAddress='" + emailAddress
                + '\'' + ", emailType=" + emailType
                + '}';
    }

}
