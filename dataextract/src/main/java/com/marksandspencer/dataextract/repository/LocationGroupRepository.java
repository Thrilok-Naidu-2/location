package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.LocationGroup;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationGroupRepository extends MongoRepository<LocationGroup, String> {
}
