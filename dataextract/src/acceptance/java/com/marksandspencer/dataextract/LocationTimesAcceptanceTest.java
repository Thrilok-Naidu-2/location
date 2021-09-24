package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.LocationConfig;
import com.marksandspencer.dataextract.configuration.LocationTimesExtractConfig;
import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import com.marksandspencer.dataextract.repository.LocationTimesRepository;
import com.marksandspencer.dataextract.testdata.LocationTimesTestDataFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.readFile;
import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.skyscreamer.jsonassert.JSONAssert.assertEquals;

public class LocationTimesAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = LocationTimesExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/locations/v1/dataextract/times";

    private static final String RESOURCE_URL_HEAD = "https://esecpdevdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-location-times.schema.json";

    private static final String EXPECTED_FORMAT = "com/marksandspencer/dataextract/expectedLocationTimesDataExtract.json";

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

    @Value("${storage.blob.resourceContext.locationTimesExtract.extractIntervalUnit}")
    private String extractIntervalUnit;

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
    protected String getExtractIntervalUnit() {
        return extractIntervalUnit;
    }

    @Override
    protected int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    @Override
    protected void createTestEntities() {
        testEntities = LocationTimesTestDataFactory.createDefaultTestLocationTimes();
        repository.saveAll(testEntities);
    }

    @Override
    protected void deleteTestEntities() {
        repository.deleteAll(testEntities);
    }

    @Override
    protected void deleteAll() {
        repository.deleteAll();
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) throws JSONException {
        assertContent(blobContent);
        assertFormat(blobContent);
    }

    private void assertContent(ValidatableResponse blobContent) {
        LocationTimes[] allLocationTimes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(LocationTimes[].class);

        assertThat(allLocationTimes.length, equalTo(testEntities.size()));

        List<LocationTimes> locationTimesAsList = asList(allLocationTimes);

        testEntities.forEach(testEntity -> assertTestEntities(locationTimesAsList, testEntity));
    }

    /**
     * This test is additional to #assertContent(). Its aim is to validate the fields and values sent back to the client
     * because it can happen different ways even if all cases valid according to the schema.
     * This test also validates the content but less flexible and more difficult to maintain than #assertContent(). Therefore #assertContent() is considered as the primary
     * test for content. This test is considered a "nice to have" test and should be maintained as long as reasonable.
     */
    private void assertFormat(ValidatableResponse blobContent) throws JSONException {

        String bodyJson = blobContent.extract().body().asString();

        String expectedJson = readFile(EXPECTED_FORMAT);

        //Only makes sense with strict. The order should not matter, why strict can be too strict, but the presence of fields does matter, therefore strict is needed.
        assertEquals(expectedJson, bodyJson, true);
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
