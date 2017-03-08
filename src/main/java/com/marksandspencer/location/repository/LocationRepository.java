package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends MongoRepository<Location, String> {
	public Location findByLocationId(String locationId);
}
