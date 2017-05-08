package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface LocationRepository extends MongoRepository<Location, String> {
	Location findByLocationId(String locationId);

    List<Location> findByLocationIdIn(List<String> locationId);

	ArrayList<Location> findByLocationNameMatchesRegexOrderByLocationNameAsc(String regex);

    //Find by LocationId sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderByLocationIdAsc();

    //Find by Type sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderByLocationNameAsc();

    //Find by LocationId sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderByLocationIdDesc();

    //Find by Type sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderByLocationNameDesc();

    // Query where query condition set by two parameters
    @Query(" { 'locationId' : ?0 }, { 'locationName' : ?1 } ")
    Location findLocationByLocationIdAndLocationName(String locationId, String locationName);

    //Find by LocationId OR LocationName
    //This Query will check on the Id and the Name and which ever parameter it finds first it will return
    //the resulting object .i.e it won't check all LocationIds first then the all Names.
    Location findByLocationIdOrLocationName(String locationId, String locationName);
}
