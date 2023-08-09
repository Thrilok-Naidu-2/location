package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;


@Configuration
@ComponentScan(basePackages = {"com.marksandspencer.utils"},
        excludeFilters = {@ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = ValidationJsonUtils.class),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*")})
public class ApplicationConfig {


    @Value("${spring.data.mongodb.locationGroupMastercollectionName}")
    private String locationGroupMastercollectionName;

    @Value("${spring.data.mongodb.locationsGroupsCollectionName}")
    private String locationsGroupsCollectionName;

    public String getLocationGroupMastercollectionName() {
        return locationGroupMastercollectionName;
    }

    public void setLocationGroupMastercollectionName(final String locationGroupMastercollectionName) {
        this.locationGroupMastercollectionName = locationGroupMastercollectionName;
    }

    public String getLocationsGroupsCollectionName() {
        return locationsGroupsCollectionName;
    }

    public void setLocationsGroupsCollectionName(String locationsGroupsCollectionName) {
        this.locationsGroupsCollectionName = locationsGroupsCollectionName;
    }


}
