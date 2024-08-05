package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.factory.LocationGroupFactory;
import com.marksandspencer.extractor.repository.GlnLocationGroupsRepository;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocationGroupCreateUpdateHandlerTest {

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private LocationGroupRepository locationGroupRepository;

    @Mock
    private GlnLocationGroupsRepository glnLocationGroupsRepository;

    @InjectMocks
    private LocationGroupCreateUpdateHandler locationGroupCreateUpdateHandler;

    @Test
    public void shouldProcessLocationGroupListWithLocationListMasterAndLocationsGroupsWithNonExistingLocationGroup() {
        when(locationGroupRepository.findById(anyString())).thenReturn(Optional.empty());
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithBothLists();
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
        assertEquals("Not available", parseResultsWrapper.getGlnLocationGroupsList().get(0).getParentGroups().get(0).getGroups().get(0).getName());

    }

    @Test
    public void shouldProcessLocationGroupListWithNonExistingLocationGroupMasterAlone() {
        when(locationGroupRepository.findById(anyString())).thenReturn(Optional.empty());
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
        assertEquals("Name_Of_ZFDCS_007_IN_LGM", parseResultsWrapper.getLocationGroupList().get(0).getGroupName());

    }

    @Test
    public void shouldProcessLocationGroupMasterListWithExistingLocationGroupMasterAlone() {
        UpdateParseResultsWrapper parseResultsWrapper = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        when(locationGroupRepository.findById(anyString())).thenReturn(Optional.of(parseResultsWrapper.getLocationGroupList().get(0)));
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);
        assertEquals("Name_Of_ZFDCS_007_IN_LGM", parseResultsWrapper.getLocationGroupList().get(0).getGroupName());

    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingLocationGroupMasterAlone() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        LocationGroup locationGroupForMock = parseResultsWrapper1.getLocationGroupList().get(0);
        when(locationGroupRepository.findById(anyString())).thenReturn(Optional.of(locationGroupForMock));
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        assertEquals("Name_Of_ZFDCS_007_IN_LGM", parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().get(0).getGroups().get(0).getName());
    }

    @Test
    public void shouldProcessLocationGroupListWithExistingLocationGroupMasterAloneButWithDiffrentParentGroup() {
        UpdateParseResultsWrapper parseResultsWrapper1 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationGroupMasterList(new UpdateParseResultsWrapper());
        LocationGroup locationGroupForMock = parseResultsWrapper1.getLocationGroupList().get(0);
        locationGroupForMock.setParentGroupId(ParentGroupType.ZGMCCL);
        when(locationGroupRepository.findById(anyString())).thenReturn(Optional.of(locationGroupForMock));
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        assertEquals(0, parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().size());
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingLocationsGroupsAlone() {
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        assertEquals(1, parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().size());
    }

    @Test
    public void shouldProcessLocationsGroupsListWithExistingOldLocationsGroupsAlone() {
        UpdateParseResultsWrapper parseResultsWrapper2 = LocationGroupFactory.createUpdateParseResultsWrapperWithLocationsGroupsList(new UpdateParseResultsWrapper());
        locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper2);
        assertEquals(1, parseResultsWrapper2.getGlnLocationGroupsList().get(0).getParentGroups().size());
    }

}

