package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvent;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.kafka.ksql.LocationEventKsqlRepo;
import com.marksandspencer.extractor.repository.FilteredLocationEventRepository;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;




@ExtendWith(MockitoExtension.class)
public class LocationDataIntegrityProcessorTest {

    @Mock
    private final LocationRepository locationRepository = mock(LocationRepository.class);

    @Mock
    private final LocationEventKsqlRepo locationEventKsqlRepo = mock(LocationEventKsqlRepo.class);

    @Mock
    private final FilteredLocationEventRepository filteredLocationEventRepository = mock(FilteredLocationEventRepository.class);

    @Mock
    private final ApplicationConfig applicationConfig = mock(ApplicationConfig.class);

    @InjectMocks
    private LocationDataIntegrityProcessor locationDataIntegrityProcess;


    final List<Location> fullLocationList = LocationFactory.getLocationIdWithSapCodeList();

    final List<String> streamDataMap = Arrays.asList("1086", "1359");

    final List<String> streamDataMap1 = Arrays.asList("0036", "0037", "2178");

    final List<FilteredLocationEvent> filteredLocationeventsList = LocationFactory.getFilteredLocationIdWithSapCodeList();

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("27.10.2022 06:55:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("27.10.2022 08:00:00", "dd.MM.yyyy HH:mm:ss");

    public static I0882Message location ;

    public static I0882Message.MdInterface mdInterface ;

    @BeforeAll
    public static void getMessage() {
        location = I0882MessageCreator.createBareMinimumI0882MessageForI0005();
        mdInterface = I0882MessageCreator.getMdInterfaceLocation(location, 0);


    }

    @Test
    public void testGetDataIntegrityResult() throws Exception {
        when(applicationConfig.isShouldEnableEventStreamRecon()).thenReturn(true);
        when(locationRepository.findLocationByLastUpdatedSourceBetween( startTime, endTime)).thenReturn(fullLocationList);
        when(locationEventKsqlRepo.getLocationFullDocEvents( startTime.toEpochMilli(), endTime.toEpochMilli())).thenReturn(streamDataMap);
        when(filteredLocationEventRepository.findLocationByLastUpdatedBetween( startTime, endTime)).thenReturn(filteredLocationeventsList);


        DataIntegrityResult dataIntegrityResult = locationDataIntegrityProcess.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertEquals(3, dataIntegrityResult.getLocationCountInMongo());
        assertEquals(3, dataIntegrityResult.getLocationCountInSap());
        assertEquals(2, dataIntegrityResult.getAdditionalLocationsInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalLocationsInSap().size());

        assertEquals(2, dataIntegrityResult.getSapSiteCountInMongo());
        assertEquals(3, dataIntegrityResult.getSapSiteCountInSap());
        assertEquals(1, dataIntegrityResult.getAdditionalSapSiteCountInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalSapSiteCountInSap().size());
        assertEquals(3, dataIntegrityResult.getMissingLocationEvents().size());

    }

    @Test
    public void testGetDataIntegrityResultWithNoMissingEvents() throws Exception {
        when(applicationConfig.isShouldEnableEventStreamRecon()).thenReturn(true);
        when(locationRepository.findLocationByLastUpdatedSourceBetween( startTime, endTime)).thenReturn(fullLocationList);
        when(locationEventKsqlRepo.getLocationFullDocEvents( startTime.toEpochMilli(), endTime.toEpochMilli())).thenReturn(streamDataMap1);
        when(filteredLocationEventRepository.findLocationByLastUpdatedBetween( startTime, endTime)).thenReturn(filteredLocationeventsList);


        DataIntegrityResult dataIntegrityResult = locationDataIntegrityProcess.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertEquals(3, dataIntegrityResult.getLocationCountInMongo());
        assertEquals(3, dataIntegrityResult.getLocationCountInSap());
        assertEquals(2, dataIntegrityResult.getAdditionalLocationsInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalLocationsInSap().size());

        assertEquals(2, dataIntegrityResult.getSapSiteCountInMongo());
        assertEquals(3, dataIntegrityResult.getSapSiteCountInSap());
        assertEquals(1, dataIntegrityResult.getAdditionalSapSiteCountInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalSapSiteCountInSap().size());
        assertEquals(0, dataIntegrityResult.getMissingLocationEvents().size());

    }



}
