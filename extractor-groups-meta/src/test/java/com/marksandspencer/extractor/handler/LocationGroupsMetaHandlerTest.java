package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.factory.LocationGroupsMetaDataFactory;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class LocationGroupsMetaHandlerTest {

    LocationGroupsMetaHandler locationGroupsMetaHandler = new LocationGroupsMetaHandler();

    private static final List<LocationGroupsMetaData> METADATA_LIST = LocationGroupsMetaDataFactory.getClsmas03MetaDataList();

    private final LocationGroupsMetaDataRepository locationGroupsMetaDataRepository = mock(LocationGroupsMetaDataRepository.class);

    @BeforeEach
    public void before() {
        locationGroupsMetaHandler.setLocationGroupsMetaDataRepository(locationGroupsMetaDataRepository);
    }

    @Test
    public void testIfReconciledListIsSaved() {
        locationGroupsMetaHandler.saveLocationGroupsMetaData(METADATA_LIST);
        verify(locationGroupsMetaDataRepository, times(1)).saveAll(METADATA_LIST);
    }
}
