package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public interface LocationRepository extends MongoRepository<Location, String> {
	Location findByLocationId(String locationId);

    //Find by LocationId sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderByLocationIdAsc();

    //Find by Type sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderByTypeAsc();

    //Find by Name sort by order alphabetically ascending ( a -> z )
    ArrayList<Location> findAllByOrderByNameAsc();

    //Find by LocationId sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderByLocationIdDsc();

    //Find by Type sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderByTypeDsc();

    //Find by Name sort by order alphabetically descending ( z -> a )
    ArrayList<Location> findAllByOrderByNameDsc();

    // Query where query condition set by two parameters
    @Query(" { 'name' : ?0 }, { 'postcode' : ?1 } ")
    Location findLocationByNameAndPostcode(String name, String postcode);

    //Find by Name OR Postcode
    //This Query will check on the name and the description and which ever parameter it finds first it will return
    //the resulting object .i.e it won't check all names first then the all descriptions
    Location findByNameOrPostcode(String name, String postcode);
}
