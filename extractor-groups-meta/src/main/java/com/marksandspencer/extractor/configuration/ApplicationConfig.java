package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@Configuration
@ComponentScan(basePackages = {"com.marksandspencer.utils"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.locationGroupsMetaDataCollectionName}")
	private String locationGroupsMetaDataCollectionName;

	public String getLocationGroupsMetaDataCollectionName() {
		return locationGroupsMetaDataCollectionName;
	}

	public void setLocationGroupsMetaDataCollectionName(final String locationGroupsMetaDataCollectionName) {
		this.locationGroupsMetaDataCollectionName = locationGroupsMetaDataCollectionName;
	}

	@Bean
	public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
		return MongoClientSettings
				.builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
				.applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
				.applicationName("location-service-extractor-groups-meta")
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
	public XStream i0006XStream() {
		return XStreamFactory.buildXStream(I0006Message.class);
	}

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:/contract/raml/responses/location-groups.schema.json#/properties/product");
	}
}

