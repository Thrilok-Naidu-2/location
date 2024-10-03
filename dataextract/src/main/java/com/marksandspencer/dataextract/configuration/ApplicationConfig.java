package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.utils.logging.LoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebMvc
public class ApplicationConfig {

    @Value("${location.uuid.key:x-transaction-id}")
    private String appUuidKey;

    /**
     * This is used in the Location persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    /**
     * This is used in the LocationTime persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    @Value("${spring.data.mongodb.locationTimesCollection}")
    private String locationTimesCollection;

    @Value("${spring.data.mongodb.locationGroupCollection}")
    private String locationGroupCollection;

    @Value("${spring.data.mongodb.locationGroupMasterCollectionName}")
    private String locationGroupMasterCollectionName;

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
    }

    public String getLocationTimesCollection() {
        return locationTimesCollection;
    }

    public void setLocationTimesCollection(final String locationTimesCollection) {
        this.locationTimesCollection = locationTimesCollection;
    }

    public String getLocationGroupCollection() {
        return locationGroupCollection;
    }

    public void setLocationGroupCollection(String locationGroupCollection) {
        this.locationGroupCollection = locationGroupCollection;
    }

    public String getLocationGroupMasterCollectionName() {
        return locationGroupMasterCollectionName;
    }

    public void setLocationGroupMasterCollectionName(String locationGroupMasterCollectionName) {
        this.locationGroupMasterCollectionName = locationGroupMasterCollectionName;
    }

    @Bean
    public FilterRegistrationBean<LoggingFilter> filterBean() {
        final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean<>();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, true));
        filterRegBean.addUrlPatterns("/api/locations/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

}
