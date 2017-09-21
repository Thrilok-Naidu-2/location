package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.repository.LocationRepository;
import junit.framework.TestCase;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContexts;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.protocol.BasicHttpContext;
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
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Session;
import javax.net.ssl.SSLContext;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.net.URL;
import java.security.KeyStore;

import static com.marksandspencer.stack.helper.JsonUtil.getJsonField;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonNodeFromString;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonTreeFromUri;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class})
public class StackTest {

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private LocationRepository locationRepository;

    @Value("${keystore.password}")
    private String keystorePasswd;

    private String baseApiPath;

    private URL sampleResourceUri;

    private URL expectedJsonUri;

    private String sapSiteCode;

    private String productId;

    private SecurityConfig.User user;


    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + "/api/locations/v1/";
        user = securityConfig.getUser();
        sampleResourceUri = StackTest.class.getClassLoader().getResource("sample-location.xml");
        expectedJsonUri = StackTest.class.getClassLoader().getResource("expected_result.json");
    }

    @After
    public void tearDown() {
        locationRepository.delete(productId);
    }

    @Test
    public void testPushMessageGetLocation() throws JMSException, IOException, AuthenticationException {
        final String editedMessage = getModifiedXmlFile();
        final JsonNode expected = getJsonTreeFromUri(expectedJsonUri);
        //push MQ message
        simpleSend(editedMessage);
        //ensure message has fed through by waiting
        timeWait();
        //Given
        final String locationUrl = baseApiPath + "details?sapSiteCode=" + sapSiteCode;
        final HttpUriRequest request = new HttpGet(locationUrl);
        request.addHeader(new BasicScheme().authenticate(getCredentials(), request, new BasicHttpContext()));
        // When
        final HttpResponse httpResponse = HttpClientBuilder.create().setSSLSocketFactory(getSslConnectionSocketFactory()).build().execute(request);
        // Then
        assertThat("Statuscode is not as expected. returned" + httpResponse.getStatusLine().getStatusCode(),
                httpResponse.getStatusLine().getStatusCode(),
                equalTo(HttpStatus.OK.value()));

        final JsonNode actual = getJsonNodeFromResponse(httpResponse);
        assertThat("SapSiteCode should match", getJsonField(actual, "sapSiteCode"), equalTo(sapSiteCode));
        assertField(actual, expected, "locationId");
        assertField(actual, expected, "locationDescription");
        assertField(actual, expected, "locationName");

        assertField(actual, expected, "telephone");
        assertField(actual, expected, "locationProfile");
        assertField(actual, expected, "locationCategory");
        assertField(actual, expected, "locationClass");
        assertField(actual, expected, "locationClosingDate");
        assertField(actual, expected, "currencyCode");
        assertField(actual, expected, "locationOpeningDate");
        assertNotNull("locationstatus should not be null", actual.get("locationStatus"));
        assertNotNull("Address should not be null ", actual.get("address"));

        final JsonNode addressActual = actual.get("address");
        final JsonNode addressExpected = expected.get("address");
        assertField(addressActual, addressExpected, "city");
        assertField(addressActual, addressExpected, "postcode");
        assertField(addressActual, addressExpected, "country");
        assertField(addressActual, addressExpected, "addressLine");
        final JsonNode locationStatusActual = actual.get("locationStatus");
        final JsonNode locationStatusExpected = expected.get("locationStatus");
        assertField(locationStatusActual, locationStatusExpected, "blockingReason");
        assertField(locationStatusActual, locationStatusExpected, "blockFromDate");
        assertField(locationStatusActual, locationStatusExpected, "blockToDate");
    }

    private String getModifiedXmlFile() {
        try {
            final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            final DocumentBuilder db = dbf.newDocumentBuilder();
            final Document doc = db.parse(sampleResourceUri.getPath());
            final NodeList nl1 = doc.getElementsByTagName("IntlLocNo1");
            final NodeList nl2 = doc.getElementsByTagName("IntLocNo2");
            final NodeList nl3 = doc.getElementsByTagName("IntLocNoInd");
            final Node intLocNo1 = nl1.item(0);
            final Node intLocNo2 = nl2.item(0);
            final Node intLocNoInd = nl3.item(0);
            sapSiteCode = StringUtils.right(intLocNo2.getTextContent(), 4);
            productId = intLocNo1.getTextContent() + intLocNo2.getTextContent() + intLocNoInd.getTextContent();
            final StringWriter writer = new StringWriter();
            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(doc), new StreamResult(writer));
            return writer.getBuffer().toString();
        } catch (SAXException | IOException | ParserConfigurationException | TransformerException e) {
            e.printStackTrace();
            TestCase.fail();
        }
        return "";
    }

    private void timeWait() {
        try {
            System.out.println("Sleeping");
            Thread.sleep(15000);
            System.out.println("Awake");
        } catch (InterruptedException e) {
            e.printStackTrace();
            TestCase.fail();
        }
    }

    private UsernamePasswordCredentials getCredentials() {
        final UsernamePasswordCredentials creds = new UsernamePasswordCredentials(
                user.getName(), user.getPassword());
        return creds;
    }

    private void assertField(final JsonNode actual, final JsonNode expected, final String field) {
        assertNotNull(field + " should not be null" , getJsonField(actual, field));
        assertThat(field + " should match", getJsonField(actual, field), equalTo(getJsonField(expected, field)));
    }

    private void simpleSend(final String editedMessage) {
        jmsTemplate.send(new MessageCreator() {
            public Message createMessage(final Session session) throws JMSException {
                return session.createTextMessage(editedMessage);
            }
        });
    }

    private SSLConnectionSocketFactory getSslConnectionSocketFactory() {
        SSLConnectionSocketFactory sslsf = null;
        try {
            final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            final URL keyStoreUrl = StackTest.class.getClassLoader().getResource("locationservice_keystore.jks");
            final InputStream keyStoreInput = new FileInputStream(new File(keyStoreUrl.getFile()));
            keyStore.load(keyStoreInput, keystorePasswd.toCharArray());
            // Trust own CA and all self-signed certs
            final SSLContext sslcontext = SSLContexts.custom()
                    .loadTrustMaterial(keyStore,
                            new TrustSelfSignedStrategy())
                    .build();
            sslsf = new SSLConnectionSocketFactory(
                    sslcontext,
                    null,
                    null,
                    SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        } catch (Exception e) {
            e.printStackTrace();
            TestCase.fail();
        }
        return sslsf;
    }

    private JsonNode getJsonNodeFromResponse(final HttpResponse httpResponse) throws IOException {
        final String resultString = getResultStringFromResponse(httpResponse);
        return getJsonNodeFromString(resultString);
    }

    private String getResultStringFromResponse(final HttpResponse httpResponse) throws IOException {
        final HttpEntity entity = httpResponse.getEntity();
        String result = null;
        if (entity != null) {
            final InputStream inputstream = entity.getContent();
            result = convertStreamToString(inputstream);
            inputstream.close();
        }
        return result;
    }

    private static String convertStreamToString(final InputStream inputStream) {
        final BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        final StringBuilder stringBuilder = new StringBuilder();
        String line = null;
        try {
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return stringBuilder.toString();
    }



}