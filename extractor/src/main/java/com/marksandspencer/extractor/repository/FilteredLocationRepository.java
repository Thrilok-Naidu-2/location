package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvents;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FilteredLocationRepository extends MongoRepository<FilteredLocationEvents, String> {

    FilteredLocationRepository findBySapSiteCode(String sapSiteCode);

}
