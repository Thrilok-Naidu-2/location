package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import com.marksandspencer.location.exception.ValidationException;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.helper.DataReconciliationHelper;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import com.marksandspencer.location.service.impl.LocationMetaServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationMetaServiceTest {

	private LocationMetaService locationMetaService;

	private final LocationIntegrityDataRepository locationIntegrityDataRepository = mock(LocationIntegrityDataRepository.class);

	private final String startTime = "09.07.2018 06:16:37";

	private final String endTime = "09.07.2018 06:20:56";

    private final String invalidDateTime = "09-07-2018";

	public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

    private final DataIntegrityResult defaultLocationIntegrityData = LocationMetaFactory.getLocationIntegrityData();

    private final AdditionalDataSap additionalDataInSap = LocationMetaFactory.getAdditionalDataInSap();

    private final AdditionalDataMongo additionalDataInMongo = LocationMetaFactory.getAdditionalDataInMongo();

	@BeforeEach
	public void setup() {
		locationMetaService = new LocationMetaServiceImpl(locationIntegrityDataRepository);
	}

	@Test
	public void shouldReturnLocationIntegrityDataForDateRange() throws IOException, ParseException {

		Instant startTimeInstant = DataReconciliationHelper.getInstantForDateTime(startTime, DATETIME_PATTERN);
		Instant endTimeInstant = DataReconciliationHelper.getInstantForDateTime(endTime, DATETIME_PATTERN);
		when(locationIntegrityDataRepository.findDataIntegrityResultByStartTimeAndEndTime(startTimeInstant, endTimeInstant)).thenReturn(defaultLocationIntegrityData);

		final DataIntegrityResult result = locationMetaService.getLocationIntegrityDataForDateRange(startTime, endTime);
		verify(locationIntegrityDataRepository, times(1)).findDataIntegrityResultByStartTimeAndEndTime(startTimeInstant, endTimeInstant);
		assertEquals(result.getAdditionalLocationsInMongo(), defaultLocationIntegrityData.getAdditionalLocationsInMongo());
		assertEquals(result.getAdditionalLocationsInSap(), defaultLocationIntegrityData.getAdditionalLocationsInSap());
		assertEquals(result.getAdditionalSapSiteCountInMongo(), defaultLocationIntegrityData.getAdditionalSapSiteCountInMongo());
        assertEquals(result.getAdditionalSapSiteCountInSap(), defaultLocationIntegrityData.getAdditionalSapSiteCountInSap());

	}

    @Test
    public void shouldReturnReconciliationDataSapForDateRange() throws IOException, ParseException {

        Instant startTimeInstant = DataReconciliationHelper.getInstantForDateTime(startTime, DATETIME_PATTERN);
        Instant endTimeInstant = DataReconciliationHelper.getInstantForDateTime(endTime, DATETIME_PATTERN);
        when(locationIntegrityDataRepository.findByStartTimeAndEndTime(startTimeInstant, endTimeInstant, AdditionalDataSap.class)).thenReturn(additionalDataInSap);

        final AdditionalDataSap result = locationMetaService.getAdditionalDataInSap(startTime, endTime);
        verify(locationIntegrityDataRepository, times(1)).findByStartTimeAndEndTime(startTimeInstant, endTimeInstant, AdditionalDataSap.class);
        assertEquals(result.getAdditionalLocationsInSap(), additionalDataInSap.getAdditionalLocationsInSap());
        assertEquals(result.getAdditionalSapSiteCountInSap(), additionalDataInSap.getAdditionalSapSiteCountInSap());

    }

	@Test
	public void shouldReturnReconciliationDataMongoForDateRange() throws IOException, ParseException {

		Instant startTimeInstant = DataReconciliationHelper.getInstantForDateTime(startTime, DATETIME_PATTERN);
		Instant endTimeInstant = DataReconciliationHelper.getInstantForDateTime(endTime, DATETIME_PATTERN);
		when(locationIntegrityDataRepository.findByStartTimeAndEndTime(startTimeInstant, endTimeInstant, AdditionalDataMongo.class)).thenReturn(additionalDataInMongo);

		final AdditionalDataMongo result = locationMetaService.getAdditionalDataInMongo(startTime, endTime);
		verify(locationIntegrityDataRepository, times(1)).findByStartTimeAndEndTime(startTimeInstant, endTimeInstant, AdditionalDataMongo.class);
		assertEquals(result.getAdditionalLocationsInMongo(), additionalDataInMongo.getAdditionalLocationsInMongo());
		assertEquals(result.getAdditionalSapSiteCountInMongo(), additionalDataInMongo.getAdditionalSapSiteCountInMongo());

	}

    @Test
    public void shouldThrowValidationExceptionForInvalidDateTime() {
        assertThrows(ValidationException.class, () -> this.locationMetaService.getLocationIntegrityDataForDateRange(invalidDateTime, endTime));


    }

}
