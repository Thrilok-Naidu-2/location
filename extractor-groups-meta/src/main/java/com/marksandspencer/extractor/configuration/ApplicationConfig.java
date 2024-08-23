package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;


@Configuration
@ComponentScan(basePackages = {"com.marksandspencer.utils"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig {

    @Value("${spring.data.mongodb.locationGroupsMetaDataCollectionName}")
    private String locationGroupsMetaDataCollectionName;

    public String getLocationGroupsMetaDataCollectionName() {
        return locationGroupsMetaDataCollectionName;
    }

    public void setLocationGroupsMetaDataCollectionName(final String locationGroupsMetaDataCollectionName) {
        this.locationGroupsMetaDataCollectionName = locationGroupsMetaDataCollectionName;
    }


    @Bean
    public XStream i0006XStream() {
        XStream xstream = XStreamFactory.buildXStream(I0006Message.class);
        xstream.addPermission(NoTypePermission.NONE); //forbid everything
        xstream.allowTypes(new Class[]{I0006Message.class});
        return xstream;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/location-groups.schema.json#/properties/product");
    }
}

