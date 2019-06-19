package com.marksandspencer.location.repository;


import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationTimesUIRepository extends MongoRepository<LocationTimesUI, String> {

    LocationTimesUI getLocationTimesBysapSiteCode(String sapSiteCode);
}
