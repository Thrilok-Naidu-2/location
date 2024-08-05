package com.marksandspencer.extractor.scheduler;


import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvents;
import com.marksandspencer.extractor.repository.FilteredLocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FilteredLocationEventsScheduler {

    @Autowired
    FilteredLocationRepository filteredLocationRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    //(second minutes hours dayofthemonth month dayoftheweek)
    //@Scheduled(cron = "0 0/1 * * * *") // 24 hours format
    @Scheduled(cron = "0 30 10 * * ?")
    public void removeDataIntegrityDocument() {
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);
        List<FilteredLocationEvents> filteredLocationEventsList = filteredLocationRepository.findByLastUpdatedLessThan(purgeLimit);
        List<String> sapSiteCodes = filteredLocationEventsList.stream().map((filteredLocationEvent -> filteredLocationEvent.getSapSiteCode())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(filteredLocationEventsList)) {
            filteredLocationRepository.deleteAll(filteredLocationEventsList);
            logger.debug("List of deleted filtered location documents by scheduler: {}", sapSiteCodes);
        } else {
            logger.debug("There is no documents to delete for the  scheduler : {}", sapSiteCodes);
        }
    }

}