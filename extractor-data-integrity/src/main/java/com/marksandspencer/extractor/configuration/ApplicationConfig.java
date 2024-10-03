package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;


@EnableMongoAuditing
@Configuration
@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig {

    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.locationCollectionName}")
    private String locationCollectionName;

    @Value("${spring.data.mongodb.filteredLocationCollectionName}")
    private String filteredLocationCollectionName;

    @Value("${location.dataintegrity.shouldEnableEventStreamRecon:false}")
    private boolean shouldEnableEventStreamRecon;

    @Value("${location.dataintegrity.shouldEnableTimesEventStreamRecon:false}")
    private boolean shouldEnableTimesEventStreamRecon;

    public boolean isShouldEnableEventStreamRecon() {
        return shouldEnableEventStreamRecon;
    }

    public boolean isShouldEnableTimesEventStreamRecon() {
        return shouldEnableTimesEventStreamRecon;
    }


    public String getLocationCollectionName() {
        return locationCollectionName;
    }

    public void setLocationCollectionName(String locationCollectionName) {
        this.locationCollectionName = locationCollectionName;
    }

    public String getFilteredLocationCollectionName() {
        return filteredLocationCollectionName;
    }

    public void setFilteredLocationCollectionName(String filteredLocationCollectionName) {
        this.filteredLocationCollectionName = filteredLocationCollectionName;
    }

    @Bean
    public XStream i0882XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0882Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[]{I0882Message.class});
        return xStream;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:data-integrity.schema.json");
    }
}
