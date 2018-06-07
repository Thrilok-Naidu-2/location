package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.LocationsGroups;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface LocationsGroupsRepository extends MongoRepository<LocationsGroups, String> {
}
