package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;


@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig  {

    /**
     * This is used in the Location persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.filteredLocationEventsCollectionName}")
    private String filteredLocationEventsCollectionName;

    public String getFilteredLocationEventsCollectionName() {
        return filteredLocationEventsCollectionName;
    }

    public void setFilteredLocationEventsCollectionName(String filteredLocationEventsCollectionName) {
        this.filteredLocationEventsCollectionName = filteredLocationEventsCollectionName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/location.schema.json");
    }


}
