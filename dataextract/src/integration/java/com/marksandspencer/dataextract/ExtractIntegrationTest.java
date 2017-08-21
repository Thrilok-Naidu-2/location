package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.helper.DateParserUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
@Ignore
public class ExtractIntegrationTest {

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String extractServiceUri = "/api/locations/v1/dataextract";

    @Autowired
    private DataExtractService dataExtractService;


    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private LocationRepository locationRepository;

    private final Location location = new Location();

    @Before
    public void setup() {
        location.setLocationId("L001");
        location.setSapSiteCode("L001");
        location.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        location.setLocationManagerId("M001");
        location.setCurrencyCode("GBP");
        location.setLatitude("1001");
        location.setLocationClass("Class");
        location.setLocationClosingDate(DateParserUtils.formatDate("99991231"));
        location.setLocationDescription("Outlet");
        location.setLocationName("Hemel");
       // location.setLocationOpenForDeliveriesDate("yes");
        location.setLocationOpeningDate(DateParserUtils.formatDate("20151231"));
        location.setLongitude("1001");

        locationRepository.save(location);
    }


    @Test
    public void extractionStarted() throws InterruptedException {
        final String path = baseUrl + port + extractServiceUri;
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName("location");
        if (dataExtractStatus != null) {
            dataExtractStatus.setExtractTime(Instant.now().minus(9, ChronoUnit.HOURS));
            dataExtractStatusRepository.save(dataExtractStatus);
        }
        given().when().get(path).then().body(CoreMatchers.containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE)).statusCode(201);
    }

    @Test //TODO: reported as flaky by MFS-415 but worth doing the required refactoring first: MFS-402
    public void downloadExtract() throws UnsupportedEncodingException, InterruptedException {

        final String path = baseUrl + port + extractServiceUri;
        final List<Location> locationList = dataExtractService.getLocationListing();
        final String sasUri = given().when().get(path).then().extract().response().asString();
        final String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");
        final String blobContent = given().when().get(decodedSasUri).then().extract().asString();
        Assert.assertTrue(blobContent.contains(locationList.get(0).getLocationId()));
    }


    @Test
    public void checkDownloadExtractContent() throws UnsupportedEncodingException, InterruptedException {
        final String path = baseUrl + port + extractServiceUri;

        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName("location");
        if (dataExtractStatus != null) {
            dataExtractStatus.setExtractTime(Instant.now().minus(9, ChronoUnit.HOURS));
            dataExtractStatusRepository.save(dataExtractStatus);
        }
        given().when().get(path).then().body(CoreMatchers.containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE)).statusCode(201);
        Thread.sleep(100);

        final String sasUri = given().when().get(path).then().extract().response().asString();
        final String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");
        final String blobContent = given().when().get(decodedSasUri).then().extract().asString();
        Assert.assertTrue(blobContent.contains(location.getLocationId()));
    }

    @After
    public void teardown() {
        locationRepository.delete(location.getLocationId());
    }
}
