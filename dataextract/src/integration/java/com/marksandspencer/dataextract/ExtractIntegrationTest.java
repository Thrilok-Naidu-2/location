package com.marksandspencer.dataextract;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;

import com.marksandspencer.dataextract.config.Constant;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.LocationRepository;
import com.marksandspencer.dataextract.service.CsvExtractCreationService;
import com.marksandspencer.dataextract.service.DataExtractService;
import io.restassured.RestAssured;
import javafx.scene.chart.XYChart;
import org.hamcrest.CoreMatchers;
import org.junit.*;
import org.junit.runner.RunWith;

import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


/**
 * Created by b8569616_Sachin_Shetty on 02/05/2017.
 */

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
public class ExtractIntegrationTest {

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String extractServiceUri = "/api/v1/extractdata";

    @Autowired
    private DataExtractService dataExtractService;


    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private LocationRepository locationRepository;


    @Before
    public void setup(){


    }

    @Test
    public void extractionStarted() throws InterruptedException {

        final String path = baseUrl + port + extractServiceUri;
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName("location");
        dataExtractStatus.setExtractTime(Instant.now().minus(9,ChronoUnit.HOURS));
        dataExtractStatusRepository.save(dataExtractStatus);
        given().when().get(path).then().body(CoreMatchers.containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE)).statusCode(201);
    }

    @Test
    public void downloadExtract() throws UnsupportedEncodingException, InterruptedException {

        final String path = baseUrl + port + extractServiceUri;
        List<Location> locationList = dataExtractService.getLocationListing();
        String sasUri = given().when().get(path).then().extract().response().asString();
        String decodedSasUri = URLDecoder.decode(sasUri,"UTF-8");
        String blobContent = given().when().get(decodedSasUri).then().extract().asString();
        Assert.assertTrue(blobContent.contains(locationList.get(0).getLocationId()));
    }


    @Test
    public void checkDownloadExtractContent() throws UnsupportedEncodingException, InterruptedException {
        final String path = baseUrl + port + extractServiceUri;

        Location location = new Location();
        location.setLocationId("L001");
        location.setSite("Hemel");
        location.setStoreTypeCode("Depot");

        locationRepository.save(location);

        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName("location");
        dataExtractStatus.setExtractTime(Instant.now().minus(9,ChronoUnit.HOURS));
        dataExtractStatusRepository.save(dataExtractStatus);

        given().when().get(path).then().body(CoreMatchers.containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE)).statusCode(201);
        Thread.sleep(100);

        String sasUri = given().when().get(path).then().extract().response().asString();
        String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");
        String blobContent = given().when().get(decodedSasUri).then().extract().asString();


        Assert.assertTrue(blobContent.contains(location.getLocationId()));
        locationRepository.delete(location.getLocationId());
    }

}
