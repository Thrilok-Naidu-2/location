package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupsReconciliationRepository extends MongoRepository<LocationGroupsReconciliation, String> {

}
