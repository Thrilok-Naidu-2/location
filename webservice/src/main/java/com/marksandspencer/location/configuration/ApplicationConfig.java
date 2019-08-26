package com.marksandspencer.location.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.utils.logging.LoggingFilter;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.CollectorRegistry;

import java.util.List;

@Configuration
@EnableWebMvc
@EnableCaching
@PropertySource(value = {"classpath:/location.properties"}, ignoreResourceNotFound = true)
@Order(0)
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the Location persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.locationTimesCollection}")
	private String locationTimesCollection;

	@Value("${spring.data.mongodb.locationTimesUICollection}")
	private String locationTimesUICollection;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${spring.data.mongodb.locationGroupCollection}")
	private String locationGroupCollection;

	@Value("${security.azureConn:false}")
	private boolean azureConn;

	@Value("${location.uuid.key:x-transaction-id}")
	private String appUuidKey;

	@Override
	public void addResourceHandlers(final ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/static/**").addResourceLocations("/static/").setCachePeriod(3600);
		registry.addResourceHandler("swagger-ui.html")
				.addResourceLocations("classpath:/META-INF/resources/");
		registry.addResourceHandler("/webjars/**")
				.addResourceLocations("classpath:/META-INF/resources/webjars/");
	}

	@Override
	public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
		final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
		resolver.setFallbackPageable(PageRequest.of(0, 7));
		argumentResolvers.add(resolver);
	}


	@Bean
	@Profile("!test")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
		return new MongoClientURI(databaseConfig.getUri(),
				MongoClientOptions
						.builder()
						.sslEnabled(azureConn)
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
				.maxConnectionIdleTime(maxConnectionIdleTimeInMs)
				.build();
	}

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

	public String getLocationTimesUICollection() {
		return locationTimesUICollection;
	}

	public void setLocationTimesUICollection(String locationTimesUICollection) {
		this.locationTimesUICollection = locationTimesUICollection;
	}

	@Bean
	public WebServerFactory servletContainer() {
		final TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
		final LogbackValve logbackValve = new LogbackValve();
		logbackValve.setFilename("logback-access.xml");
		tomcat.addContextValves(logbackValve);
		return tomcat;
	}

	@Bean
	public FilterRegistrationBean filterBean() {
		final FilterRegistrationBean filterRegBean = new FilterRegistrationBean();
		filterRegBean.setFilter(new LoggingFilter(appUuidKey));
		filterRegBean.addUrlPatterns("/api/locations/*");
		filterRegBean.setEnabled(Boolean.TRUE);
		filterRegBean.setName("Requestloggingfilter");
		return filterRegBean;
	}

	@Bean
	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
	}


	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */
	@Bean
	ServletRegistrationBean servletRegistrationBean() {
		DefaultExports.initialize();
		return new ServletRegistrationBean(new MetricsServlet(), "/*");
	}

}
