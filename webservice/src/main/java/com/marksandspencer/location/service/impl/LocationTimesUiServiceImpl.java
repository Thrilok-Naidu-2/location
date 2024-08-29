package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.NoSapSiteCodeFoundException;
import com.marksandspencer.location.repository.LocationTimesUiRepository;
import com.marksandspencer.location.service.LocationTimesUiService;
import org.springframework.stereotype.Service;

@Service
public class LocationTimesUiServiceImpl implements LocationTimesUiService {

    private final LocationTimesUiRepository locationTimesUiRepository;

    public LocationTimesUiServiceImpl(final LocationTimesUiRepository locationTimesUiRepository) {
        this.locationTimesUiRepository = locationTimesUiRepository;
    }


    @Override
    public LocationTimesUI getLocationTimesBysapSiteCode(final String sapSiteCode) {
        final LocationTimesUI locationTimes = locationTimesUiRepository.getLocationTimesBysapSiteCode(sapSiteCode);
        if (locationTimes == null) {
            throw new NoSapSiteCodeFoundException("sapsitecode with id " + sapSiteCode + " could not be found.");
        } else {
            if (locationTimes.getHourTypes().size() != 0) {
                for (int i = 0; i < locationTimes.getHourTypes().size(); i++) {
                    if (locationTimes.getHourTypes().get(i).getHourTypeId().equals("SVC_BANK")) {
                        locationTimes.setBank(true);
                    }

                    if (locationTimes.getHourTypes().get(i).getHourTypeId().equals("STORE_OPEN_HOURS")) {
                        locationTimes.setStore(true);
                    }

                }
            }
        }
        return locationTimes;
    }

    @Override
    public MessageResponse updateLocationData(final LocationTimesUI locationTimesUI) {
        final LocationTimesUI locationTimes = locationTimesUiRepository.save(locationTimesUI);
        return new MessageResponse("Location has successfully been updated");

    }


}
