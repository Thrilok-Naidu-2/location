package com.marksandspencer.stack.configuration;

import com.marksandspencer.stack.helper.HttpUtils;
import nl.altindag.ssl.SSLFactory;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import javax.net.ssl.SSLContext;
import java.net.URI;
import java.util.Properties;

@EnableAutoConfiguration
@EnableMongoRepositories(basePackages = "com.marksandspencer.stack.repository")
@EnableMongoAuditing
@Configuration
public class ApplicationConfig {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.locationsGroupsCollectionName}")
    private String locationsGroupsCollectionName;

    @Value("${location.endpoint}")
    private String endpoint;

    @Value("${location.x-api-key}")
    private String apiKey;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServer;

    @Value("${spring.kafka.group}")
    private String groupId;

    @Value("${spring.kafka.properties.sasl.jaas.config}")
    private String jaasConfig;


    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public URI getEndpoint() {
        return URI.create(endpoint);
    }

    public void setApiKey(final String key) {
        this.apiKey = key;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    public String getLocationsGroupsCollectionName() {
        return locationsGroupsCollectionName;
    }

    public void setLocationsGroupsCollectionName(String locationsGroupsCollectionName) {
        this.locationsGroupsCollectionName = locationsGroupsCollectionName;
    }


    @Bean
    public HttpUtils httpUtils() {
        return new HttpUtils();
    }

    @Bean
    public SSLContext sslContext() throws Exception {
        var sslFactorBuilder = SSLFactory.builder();
        sslFactorBuilder.withDefaultTrustMaterial();
        sslFactorBuilder.withProtocols("TLSv1.2");
        return sslFactorBuilder.build().getSslContext();
    }

    @Bean
    @Qualifier("locationConsumer")
    public Consumer<String, String> createConsumer() {
        final Consumer<String, String> locationConsumer = new KafkaConsumer<>(getProperties());
        return locationConsumer;
    }

    @Bean
    @Qualifier("locationTimesConsumer")
    public Consumer<String, String> createLocationTimesConsumer() {
        final Consumer<String, String> locationTimesConsumer = new KafkaConsumer<>(getProperties());
        return locationTimesConsumer;
    }

    @Bean
    @Qualifier("locationGroupConsumer")
    public Consumer<String, String> createLocationGroupConsumer() {
        final Consumer<String, String> locationGroupConsumer = new KafkaConsumer<>(getProperties());
        return locationGroupConsumer;
    }

    private Properties getProperties() {
        final Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 10000);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 30000);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "1");
        props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
        props.put(SaslConfigs.SASL_MECHANISM, "PLAIN");
        props.put(SaslConfigs.SASL_JAAS_CONFIG, jaasConfig);
        return props;
    }

}
