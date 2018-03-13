package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.handler.LocationTimesUpdateHandler;
import com.marksandspencer.extractor.parser.I005MessageMarshaller;
import com.marksandspencer.extractor.parser.I005MessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.kafka.support.Acknowledgment;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LocationTimesExtractorTest {

	@Mock
	private I005MessageMarshaller i005MessageMarshaller;

	@Mock
	private I005MessageParser i005MessageParser;

	@Mock
	private LocationTimesUpdateHandler locationTimesUpdateHandler;

	@Mock
	private ConsumerRecord<?, ?> record;

	@Mock
	private Acknowledgment acknowledgment;

	@Mock
	private I005Message i005Message;

	private List<LocationTimes> allLocationTimes = new ArrayList<>();

	NullPointerException testException = new NullPointerException("Test");

	@InjectMocks
	private LocationTimesExtractor locationTimesExtractor;

	@Test
	public void successfullProcessing() {
		when(i005MessageMarshaller.unmarshal(record)).thenReturn(i005Message);
		when(i005MessageParser.parse(i005Message)).thenReturn(allLocationTimes);

		locationTimesExtractor.listen(record, acknowledgment);

		verify(locationTimesUpdateHandler).processLocationTimes(allLocationTimes);
	}

	@Test
	public void shouldThrowExceptionIfUnmarshallingFails() {
		when(i005MessageMarshaller.unmarshal(record)).thenThrow(testException);

		try {
			locationTimesExtractor.listen(record, acknowledgment);
			fail("Should throw exception");
		} catch (Exception exception) {
			//NOP
		}

		verify(i005MessageParser, never()).parse(i005Message);
		verify(locationTimesUpdateHandler, never()).processLocationTimes(allLocationTimes);
	}

	@Test
	public void shouldThrowExceptionIfParsingFails() {
		when(i005MessageMarshaller.unmarshal(record)).thenReturn(i005Message);
		when(i005MessageParser.parse(i005Message)).thenThrow(testException);

		try {
			locationTimesExtractor.listen(record, acknowledgment);
			fail("Should throw exception");
		} catch (Exception exception) {
			//NOP
		}

		verify(locationTimesUpdateHandler, never()).processLocationTimes(allLocationTimes);
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfProcessingFails() {
		when(i005MessageMarshaller.unmarshal(record)).thenReturn(i005Message);
		when(i005MessageParser.parse(i005Message)).thenReturn(allLocationTimes);
		doThrow(testException).when(locationTimesUpdateHandler).processLocationTimes(allLocationTimes);

		locationTimesExtractor.listen(record, acknowledgment);
	}

}