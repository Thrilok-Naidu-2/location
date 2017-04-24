package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public interface LocationRepository extends MongoRepository<Location, String> {
	Location findByLocationId(String locationId);

	ArrayList<Location> findBySiteMatchesRegexOrderBySiteAsc(String regex);

    //Find by LocationId sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderByLocationIdAsc();

    //Find by Type sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderBySiteAsc();

    //Find by LocationId sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderByLocationIdDesc();

    //Find by Type sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderBySiteDesc();

    // Query where query condition set by two parameters
    @Query(" { 'locationId' : ?0 }, { 'site' : ?1 } ")
    Location findLocationByLocationIdAndSite(String locationId, String site);

    //Find by LocationId OR Site
    //This Query will check on the name and the description and which ever parameter it finds first it will return
    //the resulting object .i.e it won't check all LocationIds first then the all Sites.
    Location findByLocationIdOrSite(String locationId, String site);
}
