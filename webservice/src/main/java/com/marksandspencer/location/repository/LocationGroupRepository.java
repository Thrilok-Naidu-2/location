package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.LocationGroup;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationGroupRepository extends PagingAndSortingRepository<LocationGroup, String>, MongoRepository<LocationGroup, String> {
    LocationGroup findByLocationGroupId(String locationGroupId);
}
