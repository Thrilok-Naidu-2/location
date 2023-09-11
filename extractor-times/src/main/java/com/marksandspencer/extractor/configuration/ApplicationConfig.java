package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.xstream.CommonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;


@EnableCaching
@EnableMongoAuditing
@Configuration
public class ApplicationConfig  {

    /**
     * This is used in the LocationTime persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.locationTimesCollection}")
    private String locationTimesCollection;

    public String getLocationTimesCollection() {
        return locationTimesCollection;
    }

    public void setLocationTimesCollection(final String locationTimesCollection) {
        this.locationTimesCollection = locationTimesCollection;
    }



    @Bean
    CommonUtils commonUtils() {
        return new CommonUtils();
    }
}
