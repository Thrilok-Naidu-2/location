package com.marksandspencer.location;

import com.ibm.mq.*;
import com.ibm.mq.constants.MQConstants;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.kafka.Listener;
import com.marksandspencer.location.repository.LocationRepository;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for the entire messaging pipeline, following a message from MQ to Kafka to MongoDB
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class KafkaIntegrationTest {
    @Resource
    private LocationRepository locationRepository;
    @Autowired
    private Listener listener;

    private final String TEST_FILENAME = "sample-location.xml";
    private final String TEST_ID = getLocationIdFromFile(TEST_FILENAME);
    private final String TEST_MESSAGE = getXMLFromFile(TEST_FILENAME);

    @Value("${mq.hostname}")
    private String mqHostName;

    @Value("${mq.channel}")
    private String mqChannel;

    @Value("${mq.port}")
    private int mqPort;

    @Value("${spring.kafka.timeout}")
    private int kafkaTimeout;

    @Value("${mq.queueManagerName}")
    private String mqQueueManagerName;

    @Value("${mq.queueName}")
    private String mqQueueName;

    private boolean initialized = false;

    @Before
    public void setup() throws Exception {
        if (!initialized) {
            MQEnvironment.hostname = mqHostName;
            MQEnvironment.port = mqPort;
            MQEnvironment.channel = mqChannel;
            MQEnvironment.properties.put(MQConstants.TRANSPORT_PROPERTY, MQConstants.TRANSPORT_MQSERIES);
            initialized = true;
        }
    }

    @Test
    public void addKafkaMessageSuccess() throws Exception {
        putMessageOnMQ(TEST_MESSAGE);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        assertThat(listener.getLatch().getCount()).isEqualTo(0);
        assertThat(findByLocationId(TEST_ID)).isNotNull();
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        locationRepository.delete(findByLocationId(TEST_ID));
    }

    private void putMessageOnMQ(String message) throws MQException, IOException {
        MQQueueManager qMgr = new MQQueueManager(mqQueueManagerName);
        int openOptions = MQConstants.MQOO_OUTPUT;
        MQQueue inputQ = qMgr.accessQueue(mqQueueName, openOptions);
        MQMessage mqMessage = new MQMessage();
        mqMessage.writeString(message);
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        inputQ.put(mqMessage, pmo);
        inputQ.close();
        qMgr.disconnect();
    }

    private String getLocationIdFromFile(String fileName) {
        ClassLoader classLoader = getClass().getClassLoader();
        File file = new File(classLoader.getResource(fileName).getFile());
        XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(Location.class);
        xStream.ignoreUnknownElements();
        Location location = (Location) xStream.fromXML(file);
        return location.getLocationId();
    }

    private String getXMLFromFile(String fileName) {
        ClassLoader classLoader = getClass().getClassLoader();
        File file = new File(classLoader.getResource(fileName).getFile());
        StringBuilder builder = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String currentLine;
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }
        } catch (Exception e) {
            return null;
        }
        return builder.toString();
    }

    private Location findByLocationId(String locationId) {
        return locationRepository.findByLocationId(locationId);
    }
}
