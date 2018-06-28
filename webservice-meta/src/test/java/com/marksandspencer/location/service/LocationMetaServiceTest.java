package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationIntegrityData;
import com.marksandspencer.location.domain.response.LocationCountResponse;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.impl.LocationMetaServiceImpl;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationMetaServiceTest {

	public static final String COMPLETED = "Completed";

	public static final String DATA = "data";

	public static final String FILENAME_TXT = "filename.txt";

	public static final String TEXT_PLAIN = "text/plain";

	public static final String STARTED = "Started";

	@Rule
	public ExpectedException thrown = ExpectedException.none();

	private final List<Location> defaultLocationIds = LocationMetaFactory.getLocationIds();

	private LocationMetaService locationMetaService;

	private final LocationRepository locationRepository = mock(LocationRepository.class);

	private final LocationIntegrityDataRepository locationIntegrityDataRepository = mock(LocationIntegrityDataRepository.class);

	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);

	private final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);

	private final LocationIntegrityData defaultLocationIntegrityData = LocationMetaFactory.getLocationIntegrityData();


	@Before
	public void setup() {
		locationMetaService = new LocationMetaServiceImpl(locationRepository, locationIntegrityDataRepository);
	}

	@Test
	public void shouldGetLocationsCount() {
		when(locationRepository.count()).thenReturn(100L);
		final LocationCountResponse response = locationMetaService.getLocationsCount();
		assertThat(response.getCount(), is(100L));
	}

	@Test
	public void shouldReturnCompletedIfCheckAlreadyCompleted() throws IOException, ParseException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(defaultLocationIntegrityData);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "5012068004376".getBytes());

		final LocationIntegrityData result = locationMetaService.reconcileLocationData(fromDateStr, toDateStr, firstFile);
		verify(locationIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalLocationIdsInCSV().contains("5012068004376"), true);
		assertEquals(result.getAdditionalLocationIdsInDB().contains("5012068004377"), true);

	}

	@Test
	public void shouldReturnStartedIfCheckAlreadyStarted() throws IOException, ParseException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(LocationMetaFactory.getLocationIntegrityDataStarted());
		when(locationRepository.findLocationsForDateRange(any(), any())).thenReturn(defaultLocationIds);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "5012068004376".getBytes());

		final LocationIntegrityData result = locationMetaService.reconcileLocationData(fromDateStr, toDateStr, firstFile);
		verify(locationIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), STARTED);
		assertEquals(result.getAdditionalLocationIdsInCSV().isEmpty(), true);
		assertEquals(result.getAdditionalLocationIdsInDB().isEmpty(), true);
	}

	@Test
	public void shouldReturnStartedForNew() throws IOException, ParseException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(locationRepository.findLocationsForDateRange(any(), any())).thenReturn(defaultLocationIds);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final LocationIntegrityData result = locationMetaService.reconcileLocationData(fromDateStr, toDateStr, firstFile);
		verify(locationIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), STARTED);
		assertNull(result.getAdditionalLocationIdsInCSV());
		assertNull(result.getAdditionalLocationIdsInDB());
	}

	@Test
	public void shouldReturnAdditionalRecordsDataFromCSV() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(locationRepository.findLocationsForDateRange(any(), any())).thenReturn(defaultLocationIds);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "5012068004376\n5012068004377\n5012068004379".getBytes());
		final LocationIntegrityData locationIntegrityData = locationMetaService.startDataIntegrityCheckAsync(defaultLocationIntegrityData, firstFile).get();

		Thread.sleep(2000);
		assertEquals(locationIntegrityData.getStatus(), COMPLETED);
		assertEquals(locationIntegrityData.getAdditionalLocationIdsInDB().isEmpty(), true);
		assertEquals(locationIntegrityData.getAdditionalLocationIdsInCSV().contains("5012068004379"), true);
	}

	@Test
	public void shouldReturnAdditionalRecordsDataFromDBAndCSV() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(locationRepository.findLocationsForDateRange(any(), any())).thenReturn(defaultLocationIds);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "5012068004376\n5012068004379".getBytes());

		final LocationIntegrityData locationIntegrityData = locationMetaService.startDataIntegrityCheckAsync(defaultLocationIntegrityData, firstFile).get();

		/**Below is the temp solution and we need to revisit later. Without thread sleep the below test would fail
		 * because the startDataIntegrityCheckAsync will take some time to complete as async process
		 */
		Thread.sleep(2000);

		assertEquals(locationIntegrityData.getAdditionalLocationIdsInDB().contains("5012068004377"), true);
		assertEquals(locationIntegrityData.getAdditionalLocationIdsInCSV().contains("5012068004379"), true);
	}

	@Test
	public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(locationRepository.findLocationsForDateRange(any(), any())).thenReturn(defaultLocationIds);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "5012068004376\n5012068004377".getBytes());

		final LocationIntegrityData locationIntegrityData = locationMetaService.startDataIntegrityCheckAsync(defaultLocationIntegrityData, firstFile).get();

		/**Below is the temp solution and we need to revisit later. Without thread sleep the below test would fail
		 * because the startDataIntegrityCheckAsync will take some time to complete as async process
		 */
		Thread.sleep(2000);

		assertEquals(locationIntegrityData.getStatus(), COMPLETED);
		assertEquals(locationIntegrityData.getAdditionalLocationIdsInDB().isEmpty(), true);
		assertEquals(locationIntegrityData.getAdditionalLocationIdsInCSV().isEmpty(), true);
	}

	@Test
	public void shouldReturnLocationIntegrityDataForDateRange() throws IOException, ParseException {
		when(locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(defaultLocationIntegrityData);

		final LocationIntegrityData result = locationMetaService.getLocationIntegrityDataForDateRange(fromDateStr, toDateStr);
		verify(locationIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getAdditionalLocationIdsInCSV(), defaultLocationIntegrityData.getAdditionalLocationIdsInCSV());
		assertEquals(result.getAdditionalLocationIdsInDB(), defaultLocationIntegrityData.getAdditionalLocationIdsInDB());
		assertEquals(result.getStatus(), defaultLocationIntegrityData.getStatus());

	}

}
