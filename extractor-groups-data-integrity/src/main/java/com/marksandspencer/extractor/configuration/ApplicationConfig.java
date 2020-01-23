package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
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
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"})
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.locationGroupsIntegrityCollectionName}")
	private String locationGroupsIntegrityCollectionName;

	@Value("${spring.data.mongodb.locationGroupsMetaDataCollectionName}")
	private String locationGroupsMetaDataCollectionName;


	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${security.azureConn:false}")
	private boolean azureConn;

	@Bean
	@Profile("!acceptanceTest")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
		return new MongoClientURI(databaseConfig.getUri(),
				MongoClientOptions
						.builder()
						.sslEnabled(azureConn)
						.applicationName("location-service-extractor-data-integrity")
						.maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	@Profile("!acceptanceTest")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return new MongoClient(mongoClientURI(databaseConfig));
	}

	@Bean
	@Profile("acceptanceTest")
	public MongoClientOptions mongoClientOptions() {
		return MongoClientOptions
				.builder()
				.sslEnabled(azureConn)
				.applicationName("location-service-extractor-data-integrity-test")
				.maxConnectionIdleTime(maxConnectionIdleTimeInMs)
				.build();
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
