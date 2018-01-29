package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends PagingAndSortingRepository<Location, String> {
	Location findByLocationId(String locationId);

	Location findLocationByLocationName(String locationName);

	Location findBySapSiteCode(String sapSiteCode);

    List<Location> findBySapSiteCodeIn(List<String> locationId);

    List<Location> findByLocationIdIn(List<String> locationId);

    Page<Location> findByLocationIdMatchesRegex(final Pageable pageable, String regex);

    @Query("{ 'locationName' : {$regex: ?0, $options: 'i'} } ")
    Page<Location> findByLocationName(final Pageable pageable, String locationName);

    @Query(" { 'locationId' : {$regex: ?1, $options: 'i'}, 'locationName' : {$regex: ?0, $options: 'i'} } ")
    Page<Location> findByLocationNameAndLocationId(Pageable pageable, String nameRegex, String idRegex);

    // Query where query condition set by two parameters
    @Query(" { 'locationId' : ?0 }, { 'locationName' : ?1 } ")
    Location findLocationByLocationIdAndLocationName(String locationId, String locationName);

    //Find by LocationId OR LocationName
    //This Query will check on the Id and the Name and which ever parameter it finds first it will return
    //the resulting object .i.e it won't check all LocationIds first then the all Names.
    Location findByLocationIdOrLocationName(String locationId, String locationName);
}
