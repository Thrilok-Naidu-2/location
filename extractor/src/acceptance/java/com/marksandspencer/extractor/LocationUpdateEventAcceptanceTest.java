package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvents;
import com.marksandspencer.extractor.repository.FilteredLocationRepository;
import com.marksandspencer.extractor.utils.I0005MessageFactory;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationStatus;
import com.marksandspencer.extractor.kafka.LocationExtractor;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.helper.FileUtils;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.metamodel.clazz.EntityDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;


import ch.qos.logback.classic.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public class LocationUpdateEventAcceptanceTest {

    @Autowired
    private LocationExtractor listener;

    @Autowired
    private I005Parser i005Parser;

    @Autowired
    protected FilteredLocationRepository filteredLocationRepository;

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;


    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    private static KafkaTemplate<Location, String> template;

    private final String locationFileName = "sample-location.xml";

    private final String locationFileNameWithInvalidGLN = "sample-location-with-invalid-GLN.xml";

    private final String locationFileNameWithSapSiteCode = "sample-location-with-invalid-SapSiteCode.xml";

    private final String locationFileNameWithInvalidCheckSum = "sample-location-with-invalid-checkSum.xml";

    private final String locationFileNameWithSalesOrg = "sample-location-with-salesorg.xml";

    private final String locationFileNameWithSalesOrgNew = "sample-location-with-salesorg-new.xml";

    private final String updatedLocationFileName = "sample-location-updated.xml";

    private final String validationLocationFileName = "sample-location-with-same-site-IntLoctNo2.xml";

    private final String validLocationTypeForRelaxation = "sample-location-with-valid-locationtype.xml";

    private final String locationMessage = FileUtils.readFile(locationFileName);

    private final String mockedLocationId = getMockedLocation().getLocationId();

    public static final String SAPSITECODE = "1477";

    public static final Instant LAST_UPDATED = getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String FILTERED_REASON = "Found invalid GLN for the SapSiteCode";

    private void assertForFilteredEvents(String sapSiteCode, FilteredLocationEvents expected) {
        final FilteredLocationEvents actual = findBySapSiteCode(sapSiteCode);
        assertFilteredEventsHaveSameData(expected, actual);
    }

    protected FilteredLocationEvents findBySapSiteCode(final String sapSiteCode) {
        return filteredLocationRepository.findBySapSiteCode(sapSiteCode);
    }

    private void assertFilteredEventsHaveSameData(final FilteredLocationEvents expectedSapSiteCode, final FilteredLocationEvents actualSapSiteCode) {
        final Javers javers = JaversBuilder.javers()
                .registerEntity(new EntityDefinition(FilteredLocationEvents.class, "sapSiteCode", Arrays.asList("lastUpdated", "filteredReason")))
                .build();
        final Diff diff = javers.compare(expectedSapSiteCode, actualSapSiteCode);
        assertThat(diff.getChanges()).hasSize(0);
    }


    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory
                .getLogger(Logger.ROOT_LOGGER_NAME);

        logger.addAppender(appender);
        filteredLocationRepository.save(createFilteredLocationDataForScheduler());
    }

    private FilteredLocationEvents createFilteredLocationDataForScheduler() {
        FilteredLocationEvents filteredLocationEvents = new FilteredLocationEvents();
        filteredLocationEvents.setSapSiteCode(SAPSITECODE);
        filteredLocationEvents.setLastUpdated(LAST_UPDATED);
        filteredLocationEvents.setFilteredReason(FILTERED_REASON);
        return filteredLocationEvents;
    }

    @Test
    public void testPromotionReconScheduler() {
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);
        List<FilteredLocationEvents> filteredLocationEventsList = filteredLocationRepository.findByLastUpdatedLessThan(purgeLimit);
        Assertions.assertEquals(1, filteredLocationEventsList.size());
    }

    @Test
    public void processKafkaMessageForNewLocationShouldNotEmitEvents() throws Exception {
        putMessageOnKafka(topic, locationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(300);
    }


    @Test
    public void processKafkaMessageForExistingLocationShouldEmitEvents() throws Exception {
        final String messageForLocationUpdate = FileUtils.readFile(updatedLocationFileName);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
    }

    @Test
    public void processKafkaMessageForSapSiteCodeNotEqualsIntLocNo2() throws Exception {
        final String logmsg = "sapSiteCode 0429 and IntLocNo2 00439 are different for the given message";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileName);
        FilteredLocationEvents expected = I0005MessageFactory.buildFilteredLocationEventsForSapSiteCodeNotEqualsIntLocNo2();
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.WARN.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
        assertForFilteredEvents(I0005MessageFactory.SAP_SITE_CODE, expected);
    }

    @Test
    public void processKafkaMessageForInvalidGLN() throws Exception {
        final String logmsg = "Found invalid GLN for the SapSiteCode 0429. intlLocNo1 is 0000000 intlLocNo2 is 00000 intLocNoInd is 0";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileNameWithInvalidGLN);
        FilteredLocationEvents expected = I0005MessageFactory.buildFilteredLocationEventsForInvalidGLN();
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.WARN.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
        assertForFilteredEvents(I0005MessageFactory.SAP_SITE_CODE, expected);
    }

    @Test
    public void processKafkaMessageForInvalidSapSiteCode() throws Exception {
        final String logmsg = "Location not saved due to invalid SapSiteCode 2B4A";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileNameWithSapSiteCode);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.INFO.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
    }

    @Test
    public void processKafkaMessageForInvalidCheckSum() throws Exception {
        final String logmsg = "EAN-13 CheckSum validation failed for GLN 501206800066 with given check digit 0 for the SapSiteCode 0066. Expected check digit is - 8";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileNameWithInvalidCheckSum);
        FilteredLocationEvents expected = I0005MessageFactory.buildFilteredLocationEventsForInvalidCheckSum();
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.WARN.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
        assertForFilteredEvents(I0005MessageFactory.SAP_SITE_CODE_1, expected);
    }


    @Test
    public void processKafkaMessageForSapSiteCodeNotEqualsIntLocNo2bySalesOrg() throws Exception {
        final String logmsg = "SapSiteCodeIntLocNo2 validation exception for salesOrg 6061";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileNameWithSalesOrg);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.DEBUG.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
    }

    @Test
    public void processKafkaMessageForSapSiteCodeEqualsIntLocNo2() throws Exception {
        final String logmsg = "sapSiteCode 1234 and IntLocNo2 1234 are different for the given message";
        final String messageForLocationUpdate = FileUtils.readFile(validationLocationFileName);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertFalse(
                captor.getAllValues().stream()
                        .filter(event -> Level.WARN.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
    }

    @Test
    public void processKafkaMessageForSapSiteCodeNotEqualsIntLocNo2byLocationType() throws Exception {
        final String logmsg = "SapSiteCodeIntLocNo2 validation exception for locationType 07";
        final String messageForLocationUpdate = FileUtils.readFile(validLocationTypeForRelaxation);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.DEBUG.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );

    }

    @Test
    public void processKafkaDifferentGln() throws Exception {
        final String logmsg = "GLN of site 0429 updated from 5012068004390 to 5021897000152, which may break downstream systems";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileNameWithSalesOrg);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        final String newMessageForLocationUpdate = FileUtils.readFile(locationFileNameWithSalesOrgNew);
        putMessageOnKafka(topic, newMessageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.WARN.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
    }

    @Test
    public void processKafkaIdenticalGln() throws Exception {
        final String logmsg = "Location already exists";
        final String messageForLocationUpdate = FileUtils.readFile(locationFileNameWithSalesOrg);
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        final String newMessageForLocationUpdate = FileUtils.readFile(locationFileNameWithSalesOrg);
        putMessageOnKafka(topic, newMessageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.DEBUG.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
    }


    @AfterEach
    public void tearDown() throws Exception {
        Thread.sleep(10000);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }

    private Location getMockedLocation() {
        final Location location = new Location();
        location.setLocationDescription("LIVERPOOL");
        location.setLocationId("5012068004396");
        location.setSapSiteCode("0439");
        location.setLocationName("LIVERPOOL");
        location.setLocationStatus(new LocationStatus());
        location.setCurrencyCode("GBP");
        location.setLanguage("EN");
        location.setOperatorId("N0100007");
        return location;
    }

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

}