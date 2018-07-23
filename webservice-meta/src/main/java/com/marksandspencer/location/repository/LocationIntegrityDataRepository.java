package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.LocationIntegrityData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;


/**
 * This class is the list of mongo queries that return Location objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface LocationIntegrityDataRepository extends MongoRepository<LocationIntegrityData, String> {


	LocationIntegrityData findByFromDateAndToDate(LocalDate dateFrom, LocalDate dateTo);
}
