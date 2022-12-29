package com.marksandspencer.stack.configuration;

import com.marksandspencer.stack.helper.HttpUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import nl.altindag.ssl.SSLFactory;
import java.nio.file.Paths;

import javax.net.ssl.SSLContext;
import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@EnableCaching
@EnableAutoConfiguration
@EnableMongoRepositories(basePackages = "com.marksandspencer.stack.repository")
@EnableMongoAuditing
@Configuration
public class ApplicationConfig {

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

    @Value("${spring.data.mongodb.locationsGroupsCollectionName}")
    private String locationsGroupsCollectionName;

//	@Value("${mq.broker}")
//	private String defaultBrokerUrl;
//
//	@Value("${mq.queue}")
//	private String mqQueue;
//
//	@Value("${mq.queueI006}")
//	private String mqQueueI006;
//
//	@Value("${mq.queueManager}")
//	private String mqQueueManager;
//
//	@Value("${mq.channel}")
//	private String mqChannel;
//
//	@Value("${mq.port}")
//	private int mqPort;

	@Value("${location.endpoint}")
	private String endpoint;

	@Value("${location.x-api-key}")
	private String apiKey;

	@Value("${location.ssl.keystorePassword}")
	private String keystorePassword;

	@Value("${location.ssl.truststorePassword}")
	private String truststorePassword;

	@Value("${mq.receive-timeout}")
	private long receiveTimeout;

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
		String keystorePath = System.getenv("JAVAX_NET_SSL_KEYSTORE_PATH");
		String truststorePath = System.getenv("JAVAX_NET_SSL_TRUSTSTORE_PATH");
		var sslFactorBuilder = SSLFactory.builder();
		if (StringUtils.isNotBlank(keystorePath) && StringUtils.isNotBlank(keystorePassword)) {
			sslFactorBuilder.withIdentityMaterial(Paths.get(keystorePath), keystorePassword.toCharArray(), "jks");
		}
		sslFactorBuilder.withDefaultTrustMaterial();
		if (StringUtils.isNotBlank(truststorePath) && StringUtils.isNotBlank(truststorePassword)) {
			sslFactorBuilder.withTrustMaterial(Paths.get(truststorePath), truststorePassword.toCharArray(), "jks");
		}
		sslFactorBuilder.withProtocols("TLSv1.2");
		return sslFactorBuilder.build().getSslContext();
	}

	@Bean
	public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
		return MongoClientSettings
				.builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
				.applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
				.applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
						databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
				.build();
	}

	@Bean
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return MongoClients.create(mongoClientSettings(databaseConfig));
	}
//    @Bean
//	public ConnectionFactory connectionFactory() throws JMSException {
//		final MQConnectionFactory connectionFactory = new MQConnectionFactory();
//		connectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
//		connectionFactory.setHostName(defaultBrokerUrl);
//		connectionFactory.setPort(mqPort);
//		connectionFactory.setChannel(mqChannel);
//		connectionFactory.setQueueManager(mqQueueManager);
//		return connectionFactory;
//	}
//
//	@Bean("jmsTemplateI005")
//	public JmsTemplate jmsTemplateI005() throws JMSException {
//		final JmsTemplate template = new JmsTemplate();
//		template.setConnectionFactory(connectionFactory());
//		template.setDefaultDestinationName(mqQueue);
//		return template;
//	}
//
//	@Bean("jmsTemplateI006")
//	public JmsTemplate jmsTemplateI006() throws JMSException {
//		final JmsTemplate template = new JmsTemplate();
//		template.setConnectionFactory(connectionFactory());
//		template.setDefaultDestinationName(mqQueueI006);
//		return template;
//	}
//
//	@Bean
//	public HttpUtils httpUtils() {
//		return new HttpUtils();
//	}
//
//	@Bean
//	public SSLConnectionSocketFactory sslConnectionSocketFactory() {
//		SSLConnectionSocketFactory sslsf = null;
//		try {
//			final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
//			final URL keyStoreUrl = ApplicationConfig.class.getClassLoader().getResource(FILENAME_KEYSTORE);
//			final InputStream keyStoreInput = new FileInputStream(new File(keyStoreUrl.getFile()));
//			keyStore.load(keyStoreInput, keystorePasswd.toCharArray());
//			// Trust own CA and all self-signed certs
//			final SSLContext sslcontext = SSLContexts.custom()
//					.loadTrustMaterial(keyStore,
//							new TrustSelfSignedStrategy())
//					.build();
//			sslsf = new SSLConnectionSocketFactory(
//					sslcontext,
//					null,
//					null,
//					NoopHostnameVerifier.INSTANCE);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return sslsf;
//	}
}
