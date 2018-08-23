package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;


/**
 * This class is the list of mongo queries that return Location objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface LocationIntegrityDataRepository extends MongoRepository<DataIntegrityResult, String> {

	DataIntegrityResult findDataIntegrityResultByStartTimeAndEndTime(Instant dateFrom, Instant dateTo);

    AdditionalDataSap findByStartTimeAndEndTime (Instant dateFrom, Instant dateTo);
}
