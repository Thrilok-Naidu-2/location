package com.marksandspencer.dataextract.configuration;

import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@Configuration
public class ApplicationConfig {

	/**
	 * This is used in the Location persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	/**
	 * This is used in the LocationTime persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.locationTimesCollection}")
	private String locationTimesCollection;

	@Value("${spring.data.mongodb.locationGroupCollection}")
	private String locationGroupCollection;

	@Value("${spring.data.mongodb.locationGroupMasterCollectionName}")
	private String locationGroupMasterCollectionName;

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	public String getLocationTimesCollection() {
		return locationTimesCollection;
	}

	public void setLocationTimesCollection(final String locationTimesCollection) {
		this.locationTimesCollection = locationTimesCollection;
	}

	public String getLocationGroupCollection() {
		return locationGroupCollection;
	}

	public void setLocationGroupCollection(String locationGroupCollection) {
		this.locationGroupCollection = locationGroupCollection;
	}

	public String getLocationGroupMasterCollectionName() {
		return locationGroupMasterCollectionName;
	}

	public void setLocationGroupMasterCollectionName(String locationGroupMasterCollectionName) {
		this.locationGroupMasterCollectionName = locationGroupMasterCollectionName;
	}

	@Bean
	SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
		final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
		springBootMetricsCollector.register();
		return springBootMetricsCollector;
	}

	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */
	@Bean
	ServletRegistrationBean servletRegistrationBean() {
		DefaultExports.initialize();
		return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
	}

}
