package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


/**
 * This class is the list of mongo queries that return Product objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface LocationRepository extends MongoRepository<Location, String> {

	@Query(value = "{lastUpdated : {$gte : ?0 , $lt : ?1 }}")
	List<Location> findLocationsForDateRange(Instant from, Instant to);
}
