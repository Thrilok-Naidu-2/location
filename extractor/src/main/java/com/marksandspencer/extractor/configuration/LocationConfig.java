package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties
public class LocationConfig {

    @Value("#{'${location.saleOrgIdsToIgnoreForSiteIdValidation}'.split(',')}")
    private List<String> saleOrgIdsToIgnoreForSiteIdValidation;

    public List<String> getSaleOrgIdsToIgnoreForSiteIdValidation() {
        return saleOrgIdsToIgnoreForSiteIdValidation;
    }

    public void setSaleOrgIdsToIgnoreForSiteIdValidation(List<String> saleOrgIdsToIgnoreForSiteIdValidation) {
        this.saleOrgIdsToIgnoreForSiteIdValidation = saleOrgIdsToIgnoreForSiteIdValidation;
    }
}
