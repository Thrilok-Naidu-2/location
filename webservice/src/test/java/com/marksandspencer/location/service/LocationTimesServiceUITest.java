package com.marksandspencer.location.service;


import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.NoSapSiteCodeFoundException;
import com.marksandspencer.location.repository.LocationTimesUIRepository;
import com.marksandspencer.location.service.impl.LocationTimesUIServiceImpl;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class LocationTimesServiceUITest {

    private static final String sapSiteCode = "0071";

    @Mock
    private LocationTimesUIRepository locationTimesUIRepository;

    @InjectMocks
    @Autowired
    private LocationTimesUIServiceImpl locationTimesServiceUi;

    @Test
    public void shouldGetLocationTimesByLocationId() {
        LocationTimesUI defaultLocationTimesUI = LocationTimesTestDataFactory.getDefaultLocationTimesUI();
        String sapSiteCode = defaultLocationTimesUI.getSapSiteCode();
        when(locationTimesUIRepository.getLocationTimesBysapSiteCode(sapSiteCode)).thenReturn(defaultLocationTimesUI);
        final LocationTimesUI locationTimesUI = locationTimesServiceUi.getLocationTimesBysapSiteCode(sapSiteCode);
        assertThat(locationTimesUI, equalTo(defaultLocationTimesUI));
    }

    @Test
    public void shouldGetNoLocationTimesExceptionForMissingTimes() {
        when(locationTimesUIRepository.getLocationTimesBysapSiteCode(sapSiteCode)).thenReturn(null);
        locationTimesServiceUi = new LocationTimesUIServiceImpl(locationTimesUIRepository);
        assertThrows(NoSapSiteCodeFoundException.class, () -> locationTimesServiceUi.getLocationTimesBysapSiteCode(sapSiteCode));
    }

    @Test
    public void shouldUpdateLocation() {
        MessageResponse locationPostSuccess = new MessageResponse("Location has successfully been updated");
        final MessageResponse messageResponse = locationTimesServiceUi.updateLocationData(LocationTimesTestDataFactory.getDefaultLocationTimesUI());
        assertThat(locationPostSuccess.getMessage(), equalTo(messageResponse.getMessage()));

    }
}
