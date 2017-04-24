package com.marksandspencer.location;

import com.ibm.mq.MQEnvironment;
import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.ibm.mq.constants.MQConstants;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.kafka.LocationKafkaListener;
import com.marksandspencer.location.repository.LocationRepository;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for the entire messaging pipeline, following a message from MQ to Kafka to MongoDB.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class KafkaIntegrationTest {
    @Resource
    private LocationRepository locationRepository;

    @Autowired
    private LocationKafkaListener listener;

    private final String locationFileName = "sample-location.xml";

    private final String updatedLocationFileName = "sample-location-updated.xml";

    private final Location location = (Location) FileUtils.convertXmlFileToObject(locationFileName, Location.class);

    private final Location updatedLocation = (Location) FileUtils.convertXmlFileToObject(updatedLocationFileName, Location.class);

    private final String locationId = location.getLocationId();

    private final String locationMessage = FileUtils.readFile(locationFileName);

    private final String updatedLocationMessage = FileUtils.readFile(updatedLocationFileName);

    @Value("${mq.hostname}")
    private String mqHostName;

    @Value("${mq.channel}")
    private String mqChannel;

    @Value("${mq.port}")
    private int mqPort;

    @Value("${kafka.timeout}")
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
        putMessageOnMq(locationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        assertThat(listener.getLatch().getCount()).isEqualTo(0);
        assertThat(findByLocationId(locationId)).isNotNull();
    }

    @Test
    public void updateKafkaMessageSuccess() throws Exception {
        addKafkaMessageSuccess();
        listener.resetLatch();
        putMessageOnMq(updatedLocationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        assertThat(listener.getLatch().getCount()).isEqualTo(0);
        final Location addedLocation = findByLocationId(locationId);
        assertThat(addedLocation).isNotNull();
        assertThat(addedLocation).isNotEqualTo(location);
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        //locationRepository.delete(findByLocationId(locationId));
    }

    private void putMessageOnMq(final String message) throws MQException, IOException {
        final MQQueueManager qMgr = new MQQueueManager(mqQueueManagerName);
        final int openOptions = MQConstants.MQOO_OUTPUT;
        final MQQueue inputQ = qMgr.accessQueue(mqQueueName, openOptions);
        final MQMessage mqMessage = new MQMessage();
        mqMessage.writeString(message);
        final MQPutMessageOptions pmo = new MQPutMessageOptions();
        inputQ.put(mqMessage, pmo);
        inputQ.close();
        qMgr.disconnect();
    }

    private Location findByLocationId(final String locationId) {
        return locationRepository.findByLocationId(locationId);
    }
}
