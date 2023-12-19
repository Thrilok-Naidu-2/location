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
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Component
public class LocationGroupsFullDocEventPullQueryRepository {

    @Value("${ksqlDB.locationGroupsFullDocumentEventStream}")
    private String locationGroupsFullDocumentEventStream;

    public static final String PULL_QUERY_SQL_1 = "SELECT GLN FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND ROWTIME < ";

    public static final String PULL_QUERY_SQL_4 = ";";

    public static final String LOCATION_GROUPS_ID = "GLN";

    @Autowired
    Client ksqlDbClient;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public List<String> getLocationGroupsFullDocEvents(long startTime, long endTime) {
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(locationGroupsFullDocumentEventStream).append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3).append(endTime).append(PULL_QUERY_SQL_4).toString();
        List<String> streamDataMap = new ArrayList<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).map(obj1 -> obj1.getString(LOCATION_GROUPS_ID)).collect(Collectors.toList());
        } catch (ExecutionException | InterruptedException e) {
            logger.error("Event recon failed", e);
            Thread.currentThread().interrupt();
        }
        logger.info("streamDataMap size: {}", streamDataMap.size());
        return streamDataMap;
    }
}
