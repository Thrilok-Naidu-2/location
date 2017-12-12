package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationTimesRepository extends MongoRepository<LocationTimes, String> {
	LocationTimes findByLocationId(String locationId);
}
