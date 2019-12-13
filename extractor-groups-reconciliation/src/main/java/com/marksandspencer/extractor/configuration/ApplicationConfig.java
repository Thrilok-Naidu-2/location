package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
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
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(basePackages = {"com.marksandspencer.utils"})
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.locationGroupsReconciliationCollectionName}")
	private String locationGroupsReconciliationCollectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${security.azureConn:false}")
	private boolean azureConn;

	public String getLocationGroupsReconciliationCollectionName() {
		return locationGroupsReconciliationCollectionName;
	}

	public void setLocationGroupsReconciliationCollectionName(final String locationGroupsReconciliationCollectionName) {
		this.locationGroupsReconciliationCollectionName = locationGroupsReconciliationCollectionName;
	}

	@Bean
	@Profile("!test")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
		return new MongoClientURI(databaseConfig.getUri(),
				MongoClientOptions
						.builder()
						.sslEnabled(azureConn).sslInvalidHostNameAllowed(true)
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

