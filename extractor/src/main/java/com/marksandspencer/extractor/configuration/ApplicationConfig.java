package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig implements WebMvcConfigurer {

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
    public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
        return MongoClientSettings
                .builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
                .applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
                .applicationName("location-service-extractor")
                .applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
                        databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
                .build();
    }

    @Bean
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return MongoClients.create(mongoClientSettings(databaseConfig));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST");
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/location.schema.json");
    }

}
