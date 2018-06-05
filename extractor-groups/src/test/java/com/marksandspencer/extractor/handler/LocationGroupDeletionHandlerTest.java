package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.factory.LocationGroupFactory;
import com.marksandspencer.extractor.parser.I0006MessageDeletionParser;
import com.marksandspencer.extractor.repository.LocationGroupMasterRepository;
import com.marksandspencer.extractor.repository.LocationsGroupsRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LocationGroupDeletionHandlerTest {

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private I0006MessageDeletionParser i0006MessageDeletionParser;

    @Mock
    private LocationGroupMasterRepository locationGroupMasterRepository;

    @Mock
    private LocationsGroupsRepository locationsGroupsRepository;

    @InjectMocks
    LocationGroupDeletionHandler locationGroupDeletionHandler;

    @Test
    public void shouldProcessParseResultswithLocationGroupIdsAndLocationIdsLists() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte();
        when(i0006MessageDeletionParser.parse(anyObject())).thenReturn(wrapper);
        List<GlnToSapSiteCodeCache> cacheList = LocationGroupFactory.getGlnToSapSiteCodeCacheEntry();
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(cacheList);
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }

    @Test
    public void shouldIgnoreParseResultsWithSapsiteCodeLengthLessthanFour() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithInvalidLocationId();
        when(i0006MessageDeletionParser.parse(anyObject())).thenReturn(wrapper);
        locationGroupDeletionHandler.processMessage(new I0006Message());

    }

    @Test
    public void shouldThrowExcpetionOnExceptioninLocationGroupMasterDeletionFailure() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte();
        when(i0006MessageDeletionParser.parse(anyObject())).thenReturn(wrapper);
        List<GlnToSapSiteCodeCache> cacheList = LocationGroupFactory.getGlnToSapSiteCodeCacheEntry();
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(cacheList);
        doThrow(Exception.class).when(locationGroupMasterRepository).delete(anyString());
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }

    @Test
    public void shouldThrowExcpetionOnExceptioninLocationsGroupsDeletionFailure() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte();
        when(i0006MessageDeletionParser.parse(anyObject())).thenReturn(wrapper);
        List<GlnToSapSiteCodeCache> cacheList = LocationGroupFactory.getGlnToSapSiteCodeCacheEntry();
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(cacheList);
        doThrow(Exception.class).when(locationGroupMasterRepository).delete(anyString());
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }
}
