package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.thoughtworks.xstream.XStream;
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
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.locationGroupsIntegrityCollectionName}")
	private String locationGroupsIntegrityCollectionName;

	@Value("${spring.data.mongodb.locationGroupsMetaDataCollectionName}")
	private String locationGroupsMetaDataCollectionName;

	@Value("${location.dataintegrity.shouldEnableEventStreamRecon:false}")
	private boolean shouldEnableEventStreamRecon;

	@Bean
	public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
		return MongoClientSettings
				.builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
				.applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
				.applicationName("location-service-extractor-groups-data-integrity")
				.applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
						databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
				.build();
	}

	@Bean
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return MongoClients.create(mongoClientSettings(databaseConfig));
	}

	public String getLocationGroupsIntegrityCollectionName() {
		return locationGroupsIntegrityCollectionName;
	}

	public void setLocationGroupsIntegrityCollectionName(String locationGroupsIntegrityCollectionName) {
		this.locationGroupsIntegrityCollectionName = locationGroupsIntegrityCollectionName;
	}

	public String getLocationGroupsMetaDataCollectionName() {
		return locationGroupsMetaDataCollectionName;
	}

	public void setLocationGroupsMetaDataCollectionName(String locationGroupsMetaDataCollectionName) {
		this.locationGroupsMetaDataCollectionName = locationGroupsMetaDataCollectionName;
	}

	public boolean isShouldEnableEventStreamRecon() {
		return shouldEnableEventStreamRecon;
	}

	public void setShouldEnableEventStreamRecon(boolean shouldEnableEventStreamRecon) {
		this.shouldEnableEventStreamRecon = shouldEnableEventStreamRecon;
	}

	@Bean
	public XStream i0882XStream() {
		return XStreamFactory.buildXStream(I0882Message.class);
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
		return new ValidationJsonUtils("resource:data-integrity.schema.json");
	}
}
