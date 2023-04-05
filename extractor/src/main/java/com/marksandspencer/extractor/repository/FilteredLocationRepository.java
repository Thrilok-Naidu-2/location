package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvents;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface FilteredLocationRepository extends MongoRepository<FilteredLocationEvents, String> {

    FilteredLocationEvents findBySapSiteCode(String sapSiteCode);

    @Query("{lastUpdated : {$lt : ?0} }")
    List<FilteredLocationEvents> findByLastUpdatedLessThan(Instant lastUpdated);


}
