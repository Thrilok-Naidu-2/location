package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationGroupsMetaDataRepository extends MongoRepository<LocationGroupsMetaData, String> {

}
