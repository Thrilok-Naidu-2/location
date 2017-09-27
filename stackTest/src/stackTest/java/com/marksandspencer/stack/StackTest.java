package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.LocationRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Session;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;

import static com.marksandspencer.stack.helper.FileUtils.convertDocumentToString;
import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonField;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class})
public class StackTest {

    private final static String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private final static String MESSAGE_XML_FILENAME = "sample-location.xml";

    private final static String FIELD_ID = "locationId";

    private final static String PATH_BASE = "/api/locations/v1/";

    private final static String PATH_ID = "id/";

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private HttpUtils httpUtils;

    @Value("${wait.time}")
    private int waitTime;

    private String baseApiPath;

    private JsonNode expected;

    private Document document;

    private HttpResponse response;

    @Before
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @After
    public void tearDown() {
        final String id = getLocationId();
        locationRepository.delete(id);
    }

    @Test
    public void shouldGetLocationWhenMessageIsPushedToMQ() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        sendToMQ();
        waitForMessageToPassThroughStack();

        sendRequest(PATH_ID + getLocationId());

        assertResponseAsExpected();
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToMQ() throws TransformerException {
        final String message = convertDocumentToString(document);
        sendToMQ(message);
    }

    private void sendToMQ(final String message) {
        jmsTemplate.send(new MessageCreator() {
            public Message createMessage(final Session session) throws JMSException {
                return session.createTextMessage(message);
            }
        });
    }

    private void waitForMessageToPassThroughStack() throws InterruptedException {
        System.out.println("Sleeping");
        Thread.sleep(waitTime);
        System.out.println("Awake");
    }

    private String getLocationId() {
        return expected.get(FIELD_ID).asText();
    }

    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertResponseAsExpected() throws IOException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        int actualValue = response.getStatusLine().getStatusCode();
        assertThat("Status code is not as expected. Actual status was " + actualValue,
                actualValue,
                equalTo(HttpStatus.OK.value()));
    }

    private void assertResponseFieldsAsExpected() throws IOException {
        final JsonNode json = getJsonFromHttpResponse(response);
        assertResponseFieldAsExpected(json, FIELD_ID);
    }

    private void assertResponseFieldAsExpected(final JsonNode json, final String field) {
        assertNotNull(field + " should not be null" , getJsonField(json, field));
        assertThat(field + " should match", getJsonField(json, field), equalTo(getJsonField(expected, field)));
    }

}