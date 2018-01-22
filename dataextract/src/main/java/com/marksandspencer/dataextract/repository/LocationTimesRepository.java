package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationTimesRepository extends MongoRepository<LocationTimes, String> {
}
