package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.exception.InvalidParameterException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

public class LocationSearchRepositoryImpl implements LocationSearchRepository {

    private final MongoTemplate mongoTemplate;

    private static final String LOCATION_FIELD_ID = "_id";

    private static final String LOCATION_FIELD_LOCATION_NAME = "locationName";

    private static final String LOCATION_FIELD_SALES_ORGANISATION = "salesOrganisation";

    @Autowired
    public LocationSearchRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Page<Location> findByParamsMatchRegex(String locationId, String locationName, String salesOrganisation, Pageable pageable) {
        Criteria criteria = new Criteria();

        if (isNotEmpty(locationId)) {
            validateRegex("locationId", locationId);
            criteria = criteria.and(LOCATION_FIELD_ID).regex(locationId);
        }

        if (isNotEmpty(locationName)) {
            validateRegex("locationName", locationName);
            criteria = criteria.and(LOCATION_FIELD_LOCATION_NAME).regex(locationName, "i");
        }

        if (isNotEmpty(salesOrganisation)) {
            validateRegex("locationName", salesOrganisation);
            criteria = criteria.and(LOCATION_FIELD_SALES_ORGANISATION).regex(salesOrganisation);
        }


        Query query = new Query().addCriteria(criteria).with(pageable);

        List<Location> locations = mongoTemplate.find(query, Location.class);

        long total = mongoTemplate.count(query.skip(-1).limit(-1), Location.class);

        PageImpl<Location> page = new PageImpl<Location>(locations, pageable, total);

        return page;
    }

    private void validateRegex(String field, String regex) {
        try {
            Pattern.compile(regex);
        } catch (PatternSyntaxException ex) {
            throw new InvalidParameterException(String.format("Invalid value for parameter: '%s'.", field));
        }
    }
}