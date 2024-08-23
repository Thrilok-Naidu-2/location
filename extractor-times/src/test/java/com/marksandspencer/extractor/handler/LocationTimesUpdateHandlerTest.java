package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.domain.persistence.WeeklySchedule;
import com.marksandspencer.extractor.domain.persistence.WeeklyScheduleExceptionLocation;
import com.marksandspencer.extractor.repository.LocationTimesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.locationTimes;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.tradingHours;
import static java.time.Instant.parse;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocationTimesUpdateHandlerTest {

    private static final String LOCATION_ID_1 = "1000000004396";

    private static final String LOCATION_ID_2 = "1000000004397";

    private static final Instant LAST_UPDATED_SOURCE_NEW = parse("2017-09-18T15:00:41Z");

    private static final Instant LAST_UPDATED_SOURCE_OLD = parse("2016-09-18T15:00:41Z");

    private static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

    private static final WeeklyScheduleExceptionLocation NO_EXCEPTION = null;

    private static final boolean NEW_WINS = true;

    private static final boolean EXISTING_WINS = false;

    @Mock
    private WeeklySchedule base0;

    @Mock
    private WeeklySchedule base1;

    @Mock
    private WeeklySchedule base2;

    @Mock
    private WeeklyScheduleExceptionLocation tradingHOursException1;

    @Mock
    private WeeklyScheduleExceptionLocation tradingHOursException2;

    @Mock
    private LocationTimesRepository locationTimesRepository;

    @InjectMocks
    private LocationTimesUpdateHandler locationTimesUpdateHandler;


    @Test
    public void noProcessingIfInputIsNull() {

        locationTimesUpdateHandler.processLocationTimes(null);

        verify(locationTimesRepository, never()).findById(anyString());
        verify(locationTimesRepository, never()).save(any(LocationTimes.class));
    }

    @Test
    public void noProcessingIfInputIsEmpty() {

        locationTimesUpdateHandler.processLocationTimes(emptyList());

        verify(locationTimesRepository, never()).findById(anyString());
        verify(locationTimesRepository, never()).save(any(LocationTimes.class));
    }

    @Test
    public void processOneLocationTimesNoExistingOne() {

        LocationTimes locationTimes = locationTimes(LOCATION_ID_1, tradingHours(LAST_UPDATED_SOURCE_NEW, MESSAGE_ID, base1, tradingHOursException1));

        when(locationTimesRepository.findById(LOCATION_ID_1)).thenReturn(Optional.empty());

        locationTimesUpdateHandler.processLocationTimes(asList(locationTimes));

        verify(locationTimesRepository, times(1)).findById(anyString());
        verify(locationTimesRepository, times(1)).save(locationTimes);
    }

    @Test
    public void processTwoLocationTimesNoExistingOne() {

        LocationTimes locationTimes1 = locationTimes(LOCATION_ID_1, tradingHours(LAST_UPDATED_SOURCE_NEW, MESSAGE_ID, base1, tradingHOursException1));
        LocationTimes locationTimes2 = locationTimes(LOCATION_ID_2, tradingHours(LAST_UPDATED_SOURCE_NEW, MESSAGE_ID, base2, tradingHOursException2));

        when(locationTimesRepository.findById(LOCATION_ID_1)).thenReturn(Optional.empty());
        when(locationTimesRepository.findById(LOCATION_ID_2)).thenReturn(Optional.empty());

        locationTimesUpdateHandler.processLocationTimes(asList(locationTimes1, locationTimes2));

        verify(locationTimesRepository, times(2)).findById(anyString());
        verify(locationTimesRepository, times(1)).save(locationTimes1);
        verify(locationTimesRepository, times(1)).save(locationTimes2);
    }

    @Test
    public void processOneLocationTimesHasExistingOlder() {
        processOneLocationTimesWhenHasExistingOneAssertUpdate(LAST_UPDATED_SOURCE_NEW, LAST_UPDATED_SOURCE_OLD, NEW_WINS);
    }

    @Test
    public void processOneLocationTimesHasExistingSameTime() {
        processOneLocationTimesWhenHasExistingOneAssertUpdate(LAST_UPDATED_SOURCE_NEW, LAST_UPDATED_SOURCE_NEW, NEW_WINS);
    }

    @Test
    public void processOneLocationTimesHasExistingNewer() {
        processOneLocationTimesWhenHasExistingOneAssertUpdate(LAST_UPDATED_SOURCE_OLD, LAST_UPDATED_SOURCE_NEW, EXISTING_WINS);
    }

    @Test
    public void processOneLocationTimesHasExistingWithoutTradingHours() {
        LocationTimes locationTimes = locationTimes(LOCATION_ID_1, tradingHours(LAST_UPDATED_SOURCE_NEW, MESSAGE_ID, base1, tradingHOursException1));
        LocationTimes existingLocationTimes = locationTimes(LOCATION_ID_1, null);

        processOneLocationTimesWhenHasExistingOne(locationTimes, existingLocationTimes, LOCATION_ID_1);

        assertExistingLocationTimesUpdatedWithNewTradingHours(locationTimes, existingLocationTimes);
    }

    @Test
    public void processOneLocationTimesHasExistingWithoutTimestamp() {
        LocationTimes locationTimes = locationTimes(LOCATION_ID_1, tradingHours(LAST_UPDATED_SOURCE_NEW, MESSAGE_ID, base1, tradingHOursException1));
        LocationTimes existingLocationTimes = locationTimes(LOCATION_ID_1, tradingHours(null, MESSAGE_ID, base0, tradingHOursException2));

        processOneLocationTimesWhenHasExistingOne(locationTimes, existingLocationTimes, LOCATION_ID_1);

        assertExistingLocationTimesUpdatedWithNewTradingHours(locationTimes, existingLocationTimes);
    }

    @Test
    public void processOneLocationTimesWithoutTradingHoursButHasExistingOne() {
        LocationTimes locationTimes = locationTimes(LOCATION_ID_1, null);
        LocationTimes existingLocationTimes = locationTimes(LOCATION_ID_1, tradingHours(LAST_UPDATED_SOURCE_OLD, MESSAGE_ID, base0, tradingHOursException2));
        ;

        processOneLocationTimesWhenHasExistingOne(locationTimes, existingLocationTimes, LOCATION_ID_1);

        assertLocationTimesUpdateSkipped();
    }

    @Test
    public void processOneLocationTimesWithoutTimestampButHasExistingOne() {
        LocationTimes locationTimes = locationTimes(LOCATION_ID_1, tradingHours(null, MESSAGE_ID, base1, tradingHOursException1));
        LocationTimes existingLocationTimes = locationTimes(LOCATION_ID_1, tradingHours(LAST_UPDATED_SOURCE_OLD, MESSAGE_ID, base0, tradingHOursException2));
        ;

        processOneLocationTimesWhenHasExistingOne(locationTimes, existingLocationTimes, LOCATION_ID_1);

        assertLocationTimesUpdateSkipped();
    }

    private void processOneLocationTimesWhenHasExistingOneAssertUpdate(Instant newRecordTimestamp, Instant existingRecordTimestamp, boolean newWins) {
        LocationTimes locationTimes = locationTimes(LOCATION_ID_1, tradingHours(newRecordTimestamp, MESSAGE_ID, base1, tradingHOursException1));
        LocationTimes existingLocationTimes = locationTimes(LOCATION_ID_1, tradingHours(existingRecordTimestamp, MESSAGE_ID, base0, tradingHOursException2));

        processOneLocationTimesWhenHasExistingOne(locationTimes, existingLocationTimes, LOCATION_ID_1);

        if (newWins) {
            assertExistingLocationTimesUpdatedWithNewTradingHours(locationTimes, existingLocationTimes);
        } else {
            assertLocationTimesUpdateSkipped();
        }
    }

    private void processOneLocationTimesWhenHasExistingOne(LocationTimes locationTimes, LocationTimes existingLocationTimes, String locationId) {
        when(locationTimesRepository.findById(locationId)).thenReturn(Optional.of(existingLocationTimes));

        locationTimesUpdateHandler.processLocationTimes(asList(locationTimes));

        verify(locationTimesRepository, times(1)).findById(anyString());
    }

    private void assertExistingLocationTimesUpdatedWithNewTradingHours(LocationTimes locationTimes, LocationTimes existingLocationTimes) {
        ArgumentCaptor<LocationTimes> argument = ArgumentCaptor.forClass(LocationTimes.class);
        verify(locationTimesRepository).save(argument.capture());
        LocationTimes savedLocationTimes = argument.getValue();

        assertEquals(locationTimes, savedLocationTimes);
        //We set the trading hours to the existing location times to preserve any other attribute (other times should be added to location times in the future)
        assertSame(existingLocationTimes, savedLocationTimes);
    }

    private void assertLocationTimesUpdateSkipped() {
        verify(locationTimesRepository, never()).save(any(LocationTimes.class));
    }

}