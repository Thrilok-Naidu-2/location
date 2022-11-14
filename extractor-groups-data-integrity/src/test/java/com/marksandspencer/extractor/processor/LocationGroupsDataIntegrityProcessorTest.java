package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationGroupsDataIntegrityProcessorTest {

    private final LocationGroupsMetaDataRepository locationGroupsMetaDataRepository = mock(LocationGroupsMetaDataRepository.class);

    private final ApplicationConfig applicationConfig = mock(ApplicationConfig.class);

    DataIntegrityProcessor locationDataIntegrityProcessor = new LocationGroupsDataIntegrityProcessor(locationGroupsMetaDataRepository, applicationConfig);

    final List<LocationGroupsMetaData> locationListforClfmas = LocationFactory.getClfmas01MetaDataList();

    final List<LocationGroupsMetaData> locationListforClsmas = LocationFactory.getClsmas03MetaDataList();

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("06.08.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("06.08.2018 01:00:00", "dd.MM.yyyy HH:mm:ss");

    public static I0882Message locationGroupsCLFMAS;

    public static I0882Message locationGroupsCLSMAS;

    public static I0882Message.MdInterface mdInterfaceCLFMAS;

    public static I0882Message.MdInterface mdInterfaceCLSMAS;

    @BeforeAll
    public static void getMessage() {

        locationGroupsCLFMAS = I0882MessageCreator.createBareMinimumI0882MessageForI0006();
        locationGroupsCLSMAS = I0882MessageCreator.createBareMinimumI0882MessageforI0006Clsmas();
        mdInterfaceCLFMAS = I0882MessageCreator.getMdInterfaceLocation(locationGroupsCLFMAS, 0);
        mdInterfaceCLSMAS = I0882MessageCreator.getMdInterfaceLocation(locationGroupsCLSMAS, 0);

    }

    @Test
    public void testGetDataIntegrityResultforClfmas() throws Exception {

        when(locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime)).thenReturn(locationListforClfmas);

        DataIntegrityResult dataIntegrityResult = locationDataIntegrityProcessor.getDataintegrityResultforClfmas(locationGroupsCLFMAS, mdInterfaceCLFMAS, startTime, endTime);

        assertEquals(8, dataIntegrityResult.getIdocCount());
        assertEquals(4, dataIntegrityResult.getSiteCount());
        assertEquals(7, dataIntegrityResult.getMissingIDOCsInES().size());
        assertEquals(3, dataIntegrityResult.getMissingSiteIdsInES().size());

    }


    @Test
    public void testGetDataIntegrityResultforClsmas() throws Exception {

        when(locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime)).thenReturn(locationListforClsmas);

        DataIntegrityResult dataIntegrityResult = locationDataIntegrityProcessor.getDataintegrityResultforClsmas(locationGroupsCLSMAS, mdInterfaceCLSMAS, startTime, endTime);

        assertEquals(2, dataIntegrityResult.getIdocCount());
        assertEquals(2, dataIntegrityResult.getClassCount());
        assertEquals(1, dataIntegrityResult.getMissingIDOCsInES().size());
        assertEquals(1, dataIntegrityResult.getMissingGroupNameDescriptionInES().size());


    }


}
