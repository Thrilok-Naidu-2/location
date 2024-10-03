package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends MongoRepository<Location, String> {

    Location findByLocationId(String locationId);

    Location findBySapSiteCode(String sapSiteCode);
}
