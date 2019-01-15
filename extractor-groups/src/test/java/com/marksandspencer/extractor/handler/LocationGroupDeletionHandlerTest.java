package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.factory.LocationGroupFactory;
import com.marksandspencer.extractor.parser.I0006MessageDeletionParser;
import com.marksandspencer.extractor.repository.GlnLocationGroupsRepository;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.mongodb.MongoSocketWriteException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocationGroupDeletionHandlerTest {

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private I0006MessageDeletionParser i0006MessageDeletionParser;

    @Mock
    private LocationGroupRepository locationGroupRepository;

    @Mock
    private GlnLocationGroupsRepository glnLocationGroupsRepository;

    @InjectMocks
    LocationGroupDeletionHandler locationGroupDeletionHandler;

    @Test
    public void shouldProcessParseResultswithLocationGroupIdsAndLocationIdsLists() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte();
        when(i0006MessageDeletionParser.parse(any(I0006Message.class))).thenReturn(wrapper);
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }

    @Test
    public void shouldIgnoreParseResultsWithSapsiteCodeLengthLessthanFour() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithInvalidLocationId();
        when(i0006MessageDeletionParser.parse(any(I0006Message.class))).thenReturn(wrapper);
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }

    @Test
    public void shouldThrowExcpetionOnExceptioninLocationGroupMasterDeletionFailure() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte();
        when(i0006MessageDeletionParser.parse(any(I0006Message.class))).thenReturn(wrapper);
        doThrow(MongoSocketWriteException.class).when(locationGroupRepository).deleteById(anyString());
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }

    @Test
    public void shouldThrowExcpetionOnExceptioninLocationsGroupsDeletionFailure() {
        DeleteParseResultsWrapper wrapper = LocationGroupFactory.getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte();
        when(i0006MessageDeletionParser.parse(any(I0006Message.class))).thenReturn(wrapper);
        doThrow(MongoSocketWriteException.class).when(locationGroupRepository).deleteById(anyString());
        locationGroupDeletionHandler.processMessage(new I0006Message());
    }
}
