package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.LocationGroupMaster;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationGroupMasterRepository extends MongoRepository<LocationGroupMaster, String> {

}
