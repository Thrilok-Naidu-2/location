package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface LocationGroupMasterRepository extends MongoRepository<LocationGroup, String> {
}
