package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.LocationConfig;
import com.marksandspencer.dataextract.configuration.LocationGroupExtractConfig;
import com.marksandspencer.dataextract.domain.LocationGroup;
import com.marksandspencer.dataextract.repository.LocationGroupRepository;
import com.marksandspencer.dataextract.testdata.LocationGroupFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.readFile;
import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.skyscreamer.jsonassert.JSONAssert.assertEquals;

public class LocationGroupAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = LocationGroupExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/locations/v1/group/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-location-group.schema.json";

    private static final String EXPECTED_FORMAT = "com/marksandspencer/dataextract/expectedLocationGroupDataExtract.json";

    @Autowired
    private LocationConfig locationConfig;

    @Autowired
    private LocationGroupRepository repository;

    @Value("${storage.blob.resourceContext.locationGroupExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.locationGroupExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.locationGroupExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.locationGroupExtract.blobName}")
    private String blobName;

    private List<LocationGroup> testEntities;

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
        testEntities = LocationGroupFactory.getLocationGroups();
        repository.save(testEntities);
    }

    @Override
    protected void deleteTestEntities() {
        repository.delete(testEntities);
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) throws JSONException {
        assertContent(blobContent);
        assertFormat(blobContent);
    }

    private void assertContent(ValidatableResponse blobContent) {
        LocationGroup[] allLocationGroups =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(LocationGroup[].class);

        assertThat(allLocationGroups.length, equalTo(testEntities.size()));

        List<LocationGroup> locationGroupAsList = asList(allLocationGroups);

        testEntities.forEach(testEntity -> assertTestEntities(locationGroupAsList, testEntity));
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

    private void assertTestEntities(List<LocationGroup> allLocationGroups, LocationGroup testEntity) {
        assertTrue(allLocationGroups.contains(testEntity));
    }

}
