package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.mongodb.MongoClientOptions;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Collection;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(basePackages = {"com.marksandspencer.utils"}, excludeFilters = {@ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = ValidationJsonUtils.class)})
public class ApplicationConfig extends WebMvcConfigurerAdapter {


    @Value("${spring.data.mongodb.locationGroupMastercollectionName}")
    private String locationGroupMastercollectionName;

    @Value("${spring.data.mongodb.locationsGroupsCollectionName}")
    private String locationsGroupsCollectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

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
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        return MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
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
