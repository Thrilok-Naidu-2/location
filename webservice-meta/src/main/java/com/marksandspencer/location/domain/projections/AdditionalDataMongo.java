package com.marksandspencer.location.domain.projections;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;


public class AdditionalDataMongo {

    @JsonProperty
    private List<String> additionalLocationsInMongo;

    @JsonProperty
    private List<String> additionalSapSiteCountInMongo;

    public List<String> getAdditionalLocationsInMongo() {
        return additionalLocationsInMongo;
    }

    public List<String> getAdditionalSapSiteCountInMongo() {
        return additionalSapSiteCountInMongo;
    }


    public AdditionalDataMongo(List<String> additionalLocationsInMongo, List<String> additionalSapSiteCountInMongo) {
        this.additionalLocationsInMongo = additionalLocationsInMongo;
        this.additionalSapSiteCountInMongo = additionalSapSiteCountInMongo;
    }
}
