package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.location.times.LocationTimes;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationTimesRepository extends MongoRepository<LocationTimes, String> {
}
