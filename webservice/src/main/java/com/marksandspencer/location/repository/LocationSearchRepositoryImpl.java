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

        try {
            if (isNotEmpty(locationId)) {
                criteria = criteria.and(LOCATION_FIELD_ID).regex(locationId);
            }

            if (isNotEmpty(locationName)) {
                criteria = criteria.and(LOCATION_FIELD_LOCATION_NAME).regex(locationName, "i");
            }

            if (isNotEmpty(salesOrganisation)) {
                criteria = criteria.and(LOCATION_FIELD_SALES_ORGANISATION).regex(salesOrganisation);
            }
        } catch (PatternSyntaxException ex) {
            // This exception is thrown when there is an attempt to compile invalid string to pattern.
            String fieldName = null;
            String value = ex.getPattern();

            if (ex.getPattern().equals(locationName)) {
                fieldName = "locationName";
            } else if (ex.getPattern().equals(locationId)) {
                fieldName = "locationId";
            } else if (ex.getPattern().equals(salesOrganisation)) {
                fieldName = "salesOrganisation";
            }

            String errorMessage = fieldName != null
                    ? String.format("Parameter '%s' has an invalid value '%s'.", fieldName, value)
                    : String.format("Invalid parameter value: '%s'.", value);

            throw new InvalidParameterException(errorMessage);
        }


        Query query = new Query().addCriteria(criteria).with(pageable);

        List<Location> locations = mongoTemplate.find(query, Location.class);

        long total = mongoTemplate.count(query.skip(-1).limit(-1), Location.class);

        PageImpl<Location> page = new PageImpl<Location>(locations, pageable, total);

        return page;
    }
}