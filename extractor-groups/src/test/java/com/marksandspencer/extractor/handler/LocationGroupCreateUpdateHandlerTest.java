package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.persistence.LocationsGroups;
import com.marksandspencer.extractor.domain.persistence.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.factory.LocationGroupFactory;
import com.marksandspencer.extractor.repository.LocationGroupMasterRepository;
import com.marksandspencer.extractor.repository.LocationsGroupsRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LocationGroupCreateUpdateHandlerTest {

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private LocationGroupMasterRepository locationGroupMasterRepository;

    @Mock
    private LocationsGroupsRepository locationsGroupsRepository;

    @InjectMocks
    private LocationGroupCreateUpdateHandler locationGroupCreateUpdateHandler;


    @Before
    public void setUp() {
    }

    @Test
    public void shouldProcessLocationGroupListWithLocationListMasterAndLocationsGroupsWithNonExistingLocationGroup() {
        when(locationGroupMasterRepository.findOne(anyString())).thenReturn(null);
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithBothLists();
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
        Assert.assertEquals("Not available", parseResultsWrapper.getLocationsGroupsList().get(0).getParentGroups().get(0).getGroups().get(0).getName());

    }

    @Test
    public void shouldProcessLocationGroupListWithNonExistingLocationGroupMasterAlone() {
        when(locationGroupMasterRepository.findOne(anyString())).thenReturn(null);
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
    }

    @Test
    public void shouldProcessLocationGroupMasterListWithExistingLocationGroupMasterAlone() {
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        when(locationGroupMasterRepository.findOne(anyString())).thenReturn(parseResultsWrapper.getLocationGroupList().get(0));
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingLocationGroupMasterAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        LocationGroup locationGroupForMock = parseResultsWrapper1.getLocationGroupList().get(0);
        when(locationGroupMasterRepository.findOne(anyString())).thenReturn(locationGroupForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals("Name_Of_ZFDCS_007_IN_LGM", parseResultsWrapper2.getLocationsGroupsList().get(0).getParentGroups().get(0).getGroups().get(0).getName());
    }

    @Test
    public void shouldProcessLocationGroupListWithExistingLocationGroupMasterAloneButWithDiffrentParentGroup() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        LocationGroup locationGroupForMock = parseResultsWrapper1.getLocationGroupList().get(0);
        locationGroupForMock.setParentGroupId(ParentGroupType.ZGMCCL);
        when(locationGroupMasterRepository.findOne(anyString())).thenReturn(locationGroupForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals(0, parseResultsWrapper2.getLocationsGroupsList().get(0).getParentGroups().size());
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingLocationsGroupsAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        LocationsGroups locationsGroupsForMock = parseResultsWrapper1.getLocationsGroupsList().get(0);
        when(locationsGroupsRepository.findOne(anyString())).thenReturn(locationsGroupsForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals(1, parseResultsWrapper2.getLocationsGroupsList().get(0).getParentGroups().size());
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingOldLocationsGroupsAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        LocationsGroups locationsGroupsForMock = parseResultsWrapper1.getLocationsGroupsList().get(0);
        locationsGroupsForMock.setLastUpdatedSource(Instant.now());
        when(locationsGroupsRepository.findOne(anyString())).thenReturn(locationsGroupsForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals(1, parseResultsWrapper2.getLocationsGroupsList().get(0).getParentGroups().size());
    }

}

