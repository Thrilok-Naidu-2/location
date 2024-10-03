package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.enums.LocationEnums;
import com.marksandspencer.extractor.domain.event.Location;
import com.marksandspencer.extractor.domain.event.OutputEvent;
import com.marksandspencer.extractor.domain.kafka.FullDocument;
import com.marksandspencer.extractor.domain.kafka.InputEvent;
import com.marksandspencer.extractor.exception.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

import static com.marksandspencer.extractor.logging.LocationConstants.SOURCE;
import static com.marksandspencer.extractor.logging.LocationConstants.SPEC_VERSION;
import static com.marksandspencer.extractor.logging.LocationConstants.TYPE;


@Component
public class OutputEventParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String CONTENT_TYPE = "application/json";

    public OutputEvent parseEvent(final InputEvent inputEvent) {
        try {
            OutputEvent outputEvent = createOutputEvent(inputEvent);
            return outputEvent;
        } catch (Exception e) {
            logger.error("Event could not be parsed", e);
            throw new ParseException("Event could not be parsed");
        }
    }

    private OutputEvent createOutputEvent(final InputEvent inputEvent) {
        OutputEvent outputEvent = new OutputEvent();

        outputEvent.setData(createLocation(inputEvent.getFullDocument()));
        outputEvent.setDatacontenttype(CONTENT_TYPE);
        outputEvent.setId(inputEvent.getId().getData());
        outputEvent.setSource(SOURCE);
        outputEvent.setSpecversion(SPEC_VERSION);
        outputEvent.setSubject(SOURCE + inputEvent.getFullDocument().getLocationId());
        if (null != inputEvent.getClusterTime()) {
            InputEvent.ClusterTime clusterTime = inputEvent.getClusterTime();
            Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
            outputEvent.setTime(time);
        }
        outputEvent.setIdoc(inputEvent.getFullDocument().getMessageId());
        outputEvent.setType(TYPE);

        return outputEvent;
    }

    private Location createLocation(FullDocument fullDocument) {

        Location location = new Location();

        location.setLocationId(fullDocument.getLocationId());
        location.setSapSiteCode(fullDocument.getSapSiteCode());
        location.setLocationDescription(fullDocument.getLocationDescription());
        location.setLocationName(fullDocument.getLocationName());
        if (null != fullDocument.getTelephone()) {
            location.setTelephone(fullDocument.getTelephone());
        }
        if (null != fullDocument.getEmail()) {
            location.setEmail(fullDocument.getEmail());
        }
        if (null != fullDocument.getAddress()) {
            location.setAddress(fullDocument.getAddress());
        }
        if (null != fullDocument.getLocationProfile()) {
            location.setLocationProfile(LocationEnums.LocationProfile.valueOf(fullDocument.getLocationProfile()));
        }
        if (null != fullDocument.getLocationCategory()) {
            location.setLocationCategory(LocationEnums.LocationCategory.valueOf(fullDocument.getLocationCategory()));
        }
        location.setCurrencyCode(fullDocument.getCurrencyCode());
        location.setLanguage(fullDocument.getLanguage());
        location.setLongitude(fullDocument.getLongitude());
        location.setLatitude(fullDocument.getLatitude());
        location.setLocationManagerId(fullDocument.getLocationManagerId());
        location.setLocationOpeningDate(fullDocument.getLocationOpeningDate());
        location.setLocationClosingDate(fullDocument.getLocationClosingDate());
        location.setLocationOpenForDeliveriesDate(fullDocument.getLocationOpenForDeliveriesDate());
        location.setTimeZoneOffset(fullDocument.getTimeZoneOffset());
        if (null != fullDocument.getLocationStatus()) {
            location.setLocationStatus(fullDocument.getLocationStatus());
        }
        location.setLegacyShortDesc(fullDocument.getLegacyShortDesc());
        if (null != fullDocument.getFacilities()) {
            location.setFacilities(fullDocument.getFacilities());
        }
        location.setSalesOrganisation(fullDocument.getSalesOrganisation());
        location.setDistributionChannel(fullDocument.getDistributionChannel());
        location.setPriceList(fullDocument.getPriceList());
        if (null != fullDocument.getcHType()) {
            location.setcHType(LocationEnums.CHType.valueOf(fullDocument.getcHType()));
        }
        if (null != fullDocument.getFoodType()) {
            location.setFoodType(LocationEnums.FoodType.valueOf(fullDocument.getFoodType()));
        }
        if (null != fullDocument.getLocationType()) {
            location.setLocationType(LocationEnums.LocationType.valueOf(fullDocument.getLocationType()));
        }
        if (null != fullDocument.getStockMaintainInd()) {
            location.setStockMaintainInd(fullDocument.getStockMaintainInd());
        }
        if (null != fullDocument.getHfssFlag()) {
            location.setHfssFlag(fullDocument.getHfssFlag());
        }
        if (null != fullDocument.getHfssDate()) {
            location.setHfssDate(fullDocument.getHfssDate());
        }

        return location;
    }

}