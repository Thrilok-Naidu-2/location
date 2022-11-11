package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface FilteredLocationEventRepository extends MongoRepository<FilteredLocationEvent, String> {
    List<FilteredLocationEvent> findLocationByLastUpdatedBetween(Instant startTime, Instant endTime);
}
