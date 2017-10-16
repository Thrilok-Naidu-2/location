package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.LocationPlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends MongoRepository<LocationPlaceholder, String> {
}
