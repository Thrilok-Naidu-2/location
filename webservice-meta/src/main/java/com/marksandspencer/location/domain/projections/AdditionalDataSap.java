package com.marksandspencer.location.domain.projections;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class AdditionalDataSap {

    @JsonProperty
    private List<String> additionalLocationsInSap;

    @JsonProperty
    private List<String> additionalSapSiteCountInSap;

    public List<String> getAdditionalLocationsInSap() {
        return additionalLocationsInSap;
    }

    public List<String> getAdditionalSapSiteCountInSap() {
        return additionalSapSiteCountInSap;
    }

    public AdditionalDataSap(List<String> additionalLocationsInSap, List<String> additionalSapSiteCountInSap) {
        this.additionalLocationsInSap = additionalLocationsInSap;
        this.additionalSapSiteCountInSap = additionalSapSiteCountInSap;
    }
}
