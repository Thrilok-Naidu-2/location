package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import com.marksandspencer.location.domain.response.MessageResponse;

public interface LocationTimesUiService {

    LocationTimesUI getLocationTimesBysapSiteCode(final String sapSiteCode);

    MessageResponse updateLocationData(final LocationTimesUI locationTimesUI);

}
