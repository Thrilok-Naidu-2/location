package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends PagingAndSortingRepository<Location, String>, LocationSearchRepository, MongoRepository<Location, String> {
    Location findByLocationId(String locationId);

    Location findBySapSiteCode(String sapSiteCode);

    List<Location> findBySapSiteCodeIn(List<String> locationId);

    List<Location> findByLocationIdIn(List<String> locationId);

}
