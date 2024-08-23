package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * This class is the list of Mongo queries that return Location objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface LocationRepository extends MongoRepository<Location, String> {

    List<Location> findLocationByLastUpdatedSourceBetween(Instant startTime, Instant endTime);
}
