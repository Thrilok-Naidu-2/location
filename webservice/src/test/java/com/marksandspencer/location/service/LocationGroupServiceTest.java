package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.LocationGroup;
import com.marksandspencer.location.repository.LocationGroupRepository;
import com.marksandspencer.location.service.impl.LocationGroupServiceImpl;
import com.marksandspencer.location.testdata.LocationGroupFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocationGroupServiceTest {

    private static final String LOCATION_GROUP_ID = "0000000001874";


    @Test
    public void shouldGetLocationGroupById() {
        final LocationGroupRepository locationGroupRepository = mock(LocationGroupRepository.class);
        final LocationGroupServiceImpl locationGroupService = new LocationGroupServiceImpl(locationGroupRepository);
        when(locationGroupRepository.findByLocationGroupId(LOCATION_GROUP_ID)).thenReturn(LocationGroupFactory.getLocationGroup());

        final LocationGroup locationGroup = locationGroupService.getLocationGroupById(LOCATION_GROUP_ID);

        assertNotNull(locationGroup);
        assertThat(locationGroup.getLocationGroupId(), is(LOCATION_GROUP_ID));
    }
}
