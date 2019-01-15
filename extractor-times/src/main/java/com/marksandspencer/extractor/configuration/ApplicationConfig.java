package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.xstream.CommonUtils;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * This is used in the LocationTime persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.locationTimesCollection}")
    private String locationTimesCollection;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    public String getLocationTimesCollection() {
        return locationTimesCollection;
    }

    public void setLocationTimesCollection(final String locationTimesCollection) {
        this.locationTimesCollection = locationTimesCollection;
    }

    @Bean
    @Profile("!test")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
        return new MongoClientURI(databaseConfig.getUri(),
                MongoClientOptions
                        .builder()
                        .sslEnabled(azureConn)
                        .applicationName("location-service-extractor-times")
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
        return MongoClientOptions
                .builder()
                .sslEnabled(azureConn)
                .applicationName("location-service-extractor-times-test")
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

    @Bean
    CommonUtils commonUtils() {
        return new CommonUtils();
    }
}
