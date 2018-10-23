package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.LocationGroupsPlaceHolder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface LocationsGroupsRepository extends MongoRepository<LocationGroupsPlaceHolder, String> {
}
