package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.LocationGroup;
import com.marksandspencer.dataextract.domain.LocationGroupInfo;
import com.marksandspencer.dataextract.domain.LocationGroupMaster;
import com.mongodb.BasicDBObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

@Repository
public class LocationGroupMasterRepositoryImpl implements LocationGroupMasterGroupingRepository {

    private final MongoTemplate mongoTemplate;

    @Autowired
    public LocationGroupMasterRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public LocationGroupInfo findGroupRelationShipsByParentGroupId() {

        final LocationGroupInfo locationGroupInfo = new LocationGroupInfo();
        final GroupOperation groupByParentGroupId = Aggregation.group("parentGroupId")
                .push(new BasicDBObject("groupId", "$_id").append("name", "$groupName"))
                .as("groups");

        locationGroupInfo.setGroupRelationships(mongoTemplate.aggregate(Aggregation.newAggregation(groupByParentGroupId), LocationGroupMaster.class, LocationGroupInfo.LocationGroupMaster.class)
                .getMappedResults());

        final List<LocationGroup> locationGroups = mongoTemplate.findAll(LocationGroup.class);
        if (isNotEmpty(locationGroups)) {
            final List<LocationGroupInfo.LocationGroup> locations = new ArrayList<>();
            locationGroupInfo.setLocations(locations);
            locationGroups.forEach(location -> locations.add(createLocation(location)));
        }
        return locationGroupInfo;
    }

    private LocationGroupInfo.LocationGroup createLocation(final LocationGroup location) {
        LocationGroupInfo.LocationGroup locationGroup = new LocationGroupInfo.LocationGroup();
        locationGroup.setId(location.getLocationId());
        if (isNotEmpty(location.getParentGroups())) {
            List<LocationGroupInfo.GroupId> groupIds = new ArrayList<>();
            locationGroup.setGroups(groupIds);
            location.getParentGroups().stream()
                    .filter(parentGroup -> isNotEmpty(parentGroup.getGroups()))
                    .forEach(parentGroup -> parentGroup.getGroups().forEach(group -> groupIds.add(createGroupId(parentGroup, group))));
        }
        return locationGroup;
    }

    private LocationGroupInfo.GroupId createGroupId(final LocationGroup.ParentGroup parentGroup, final LocationGroup.Group group) {
        LocationGroupInfo.GroupId groupId = new LocationGroupInfo.GroupId();
        groupId.setGroupId(group.getGroupId());
        groupId.setParentGroupId(parentGroup.getParentGroupId());
        return groupId;
    }
}
