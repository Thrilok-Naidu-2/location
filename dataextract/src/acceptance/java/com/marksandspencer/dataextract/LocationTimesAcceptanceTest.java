package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.LocationConfig;
import com.marksandspencer.dataextract.configuration.LocationTimesExtractConfig;
import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import com.marksandspencer.dataextract.repository.LocationTimesRepository;
import com.marksandspencer.dataextract.testdata.LocationTimesTestDataFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class LocationTimesAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = LocationTimesExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/locations/v1/times/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/blob/location.times.all.schema.json";

    @Autowired
    private LocationConfig locationConfig;

    @Autowired
    private LocationTimesRepository repository;

    @Value("${storage.blob.resourceContext.locationTimesExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.locationTimesExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.locationTimesExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.locationTimesExtract.blobName}")
    private String blobName;

    private List<LocationTimes> testEntities;

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected URI getBaseUrl() {
        return locationConfig.getEndpoint();
    }

    @Override
    protected String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + containerName + "/" + blobName;
    }

    @Override
    protected String getExtractContentSchemaJson() {
        return EXTRACT_CONTENT_SCHEMA_JSON;
    }

    @Override
    protected int getExtractInterval() {
        return extractInterval;
    }

    @Override
    protected int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    @Override
    protected void createTestEntities() {
        testEntities = LocationTimesTestDataFactory.createDefaultTestLocationTimes();
        repository.save(testEntities);
    }

    @Override
    protected void deleteTestEntities() {
        repository.delete(testEntities);
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        LocationTimes[] allLocationTimes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(LocationTimes[].class);

        assertThat(allLocationTimes.length, equalTo(testEntities.size()));

        List<LocationTimes> locationTimesAsList = asList(allLocationTimes);

        testEntities.forEach(testEntity -> assertTestEntities(locationTimesAsList, testEntity));
    }

    private void assertTestEntities(List<LocationTimes> allLocationTimes, LocationTimes testEntity) {
        resetLastUpdated(testEntity);
        assertTrue(allLocationTimes.contains(testEntity));
    }

    private void resetLastUpdated(LocationTimes testEntity) {
        //We need to ignore the last updated time stamp because we do not send it in the dataextract
        if (testEntity.getTradingHours() != null) {
            testEntity.getTradingHours().setLastUpdated(null);
        }
    }
}
