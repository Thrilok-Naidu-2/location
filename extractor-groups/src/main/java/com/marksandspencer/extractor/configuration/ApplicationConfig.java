package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(basePackages = {"com.marksandspencer.utils"}, excludeFilters = {@ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = ValidationJsonUtils.class)})
public class ApplicationConfig implements WebMvcConfigurer {


    @Value("${spring.data.mongodb.locationGroupMastercollectionName}")
    private String locationGroupMastercollectionName;

    @Value("${spring.data.mongodb.locationsGroupsCollectionName}")
    private String locationsGroupsCollectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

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

    @Bean
    @Profile("!test")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
        return new MongoClientURI(databaseConfig.getUri(),
                MongoClientOptions
                        .builder()
                        .sslEnabled(azureConn)
                        .applicationName("location-service-extractor-groups")
                        .maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!test")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return new MongoClient(mongoClientURI(databaseConfig));
    }

    @Bean
    @Profile("test")
    public MongoClientOptions mongoClientOptions() {
        return MongoClientOptions.builder()
                .sslEnabled(azureConn)
                .applicationName("location-service-extractor-groups-test")
                .maxConnectionIdleTime(maxConnectionIdleTimeInMs)
                .build();
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST");
    }
}
