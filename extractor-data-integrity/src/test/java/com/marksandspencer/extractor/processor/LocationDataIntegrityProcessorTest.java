package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.LocationIdWithSapSiteCode;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationDataIntegrityProcessorTest {

    private final LocationRepository locationRepository = mock(LocationRepository.class);

    DataIntegrityProcessor locationDataIntegrityProcessor = new LocationDataIntegrityProcessor(locationRepository);

    final List<LocationIdWithSapSiteCode> fullLocationList = LocationFactory.getLocationIdWithSapCodeList();

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("06.08.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("06.08.2018 01:00:00", "dd.MM.yyyy HH:mm:ss");

    public static I0882Message location ;

    public static I0882Message.MdInterface mdInterface ;

    @BeforeAll
    public static void getMessage() {
        location = I0882MessageCreator.createBareMinimumI0882MessageForI0005();
        mdInterface = I0882MessageCreator.getMdInterfaceLocation(location, 0);

    }

    @Test
    public void testGetDataIntegrityResult() throws Exception {
        when(locationRepository.findLocationByLastUpdatedSourceBetween( startTime, endTime)).thenReturn(fullLocationList);

        DataIntegrityResult dataIntegrityResult = locationDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertEquals(3, dataIntegrityResult.getLocationCountInMongo());
        assertEquals(3, dataIntegrityResult.getLocationCountInSap());
        assertEquals(2, dataIntegrityResult.getAdditionalLocationsInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalLocationsInSap().size());

        assertEquals(2, dataIntegrityResult.getSapSiteCountInMongo());
        assertEquals(3, dataIntegrityResult.getSapSiteCountInSap());
        assertEquals(1, dataIntegrityResult.getAdditionalSapSiteCountInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalSapSiteCountInSap().size());

    }


}
