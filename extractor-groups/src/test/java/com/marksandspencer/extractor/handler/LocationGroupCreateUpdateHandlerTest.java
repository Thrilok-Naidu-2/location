package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.factory.LocationGroupFactory;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.extractor.repository.GlnLocationGroupsRepository;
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
    private LocationGroupRepository locationGroupRepository;

    @Mock
    private GlnLocationGroupsRepository glnLocationGroupsRepository;

    @InjectMocks
    private LocationGroupCreateUpdateHandler locationGroupCreateUpdateHandler;


    @Before
    public void setUp() {
    }

    @Test
    public void shouldProcessLocationGroupListWithLocationListMasterAndLocationsGroupsWithNonExistingLocationGroup() {
        when(locationGroupRepository.findOne(anyString())).thenReturn(null);
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithBothLists();
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
        Assert.assertEquals("Not available", parseResultsWrapper.getGlnLocationGroupsList().get(0).getParentGroups().get(0).getGroups().get(0).getName());

    }

    @Test
    public void shouldProcessLocationGroupListWithNonExistingLocationGroupMasterAlone() {
        when(locationGroupRepository.findOne(anyString())).thenReturn(null);
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
    }

    @Test
    public void shouldProcessLocationGroupMasterListWithExistingLocationGroupMasterAlone() {
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        when(locationGroupRepository.findOne(anyString())).thenReturn(parseResultsWrapper.getLocationGroupList().get(0));
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingLocationGroupMasterAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        LocationGroup locationGroupForMock = parseResultsWrapper1.getLocationGroupList().get(0);
        when(locationGroupRepository.findOne(anyString())).thenReturn(locationGroupForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals("Name_Of_ZFDCS_007_IN_LGM", parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().get(0).getGroups().get(0).getName());
    }

    @Test
    public void shouldProcessLocationGroupListWithExistingLocationGroupMasterAloneButWithDiffrentParentGroup() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        LocationGroup locationGroupForMock = parseResultsWrapper1.getLocationGroupList().get(0);
        locationGroupForMock.setParentGroupId(ParentGroupType.ZGMCCL);
        when(locationGroupRepository.findOne(anyString())).thenReturn(locationGroupForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals(0, parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().size());
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingLocationsGroupsAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        GlnLocationGroups glnLocationGroupsForMock = parseResultsWrapper1.getGlnLocationGroupsList().get(0);
        when(glnLocationGroupsRepository.findOne(anyString())).thenReturn(glnLocationGroupsForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals(1, parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().size());
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingOldLocationsGroupsAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        GlnLocationGroups glnLocationGroupsForMock = parseResultsWrapper1.getGlnLocationGroupsList().get(0);
        glnLocationGroupsForMock.setLastUpdatedSource(Instant.now());
        when(glnLocationGroupsRepository.findOne(anyString())).thenReturn(glnLocationGroupsForMock);
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        Assert.assertEquals(1, parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().size());
    }

}

