package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.location.times.LocationTimes;

public interface LocationTimesService {

    LocationTimes getLocationTimesById(final String locationId);

}
