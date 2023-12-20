package com.marksandspencer.extractor.kafka.ksql;


import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LocationTimesEventKsqlRepo {

    @Value("${ksqlDB.locationTimesFullDocumentEventStream}")
    private String locationTimesFullDocumentEventStream;

    public static final String PULL_QUERY_SQL_1 = "SELECT LOCATIONID FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String PULL_QUERY_SQL_4 = ";";

    public static final String LOCATION_ID = "LOCATIONID";

    @Autowired
    Client ksqlDbClient;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public List<String> getLocationTimesFullDocEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(locationTimesFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(LOCATION_ID)).collect(Collectors.toList());
        } catch (InterruptedException interruptedException) {
            logger.error("Event recon failed: {}", interruptedException.getMessage(), interruptedException);
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            logger.error("Event recon failed: {}", exception.getMessage(), exception);
        }
        logger.info("streamDataMap size: {}", streamDataMap.size());
        return streamDataMap;
    }



}
