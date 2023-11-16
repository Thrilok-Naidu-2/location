package com.marksandspencer.location.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * This class holds a list of location Ids that can be used to search the database for the respective locations.
 * We need it as a class so we can have a wrapper that also allows XML to post the list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "sapSiteCode"
        })
public class SapSiteCodes {

    @JsonProperty("sapSiteCode")
    @Schema(description = "Legacy site ID from SAP for applications not able to build GLN. Mapping of I005/Site/Site")
    private List<String> sapSiteCode;

    public List<String> getSapSiteCode() {
        return sapSiteCode;
    }
}