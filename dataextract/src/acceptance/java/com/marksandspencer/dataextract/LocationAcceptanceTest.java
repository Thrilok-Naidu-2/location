package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.LocationConfig;
import com.marksandspencer.dataextract.configuration.LocationExtractConfig;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.testdata.LocationFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class LocationAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = LocationExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/locations/v1/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/blob/locations.schema.json";

    @Autowired
    private LocationConfig locationConfig;

    @Autowired
    private LocationRepository locationRepository;

    @Value("${storage.blob.resourceContext.locationExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.locationExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.locationExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.locationExtract.blobName}")
    private String blobName;

    private Location testEntity;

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
    protected void createTestEntity() {
        testEntity = LocationFactory.createDefaultTestLocation();
        locationRepository.save(testEntity);
    }

    @Override
    protected void deleteTestEntity() {
        locationRepository.delete(testEntity.getLocationId());
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        Location[] locations =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(Location[].class);
        System.out.println("**************************************************");
        System.out.println("**************************************************");
        System.out.println("**************************************************");
        System.out.println("**************************************************");
        System.out.println(locations.length + "   **************************************************");
        assertThat(locations.length, greaterThanOrEqualTo(1));
        System.out.println("testEntity::: " + testEntity);
        System.out.println("locations::: " + asList(locations));
        assertTrue((asList(locations).contains(testEntity)));
        System.out.println("Done");
    }
}
