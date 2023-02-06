package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.RawLocationTimesEvent;
import com.marksandspencer.extractor.factory.events.LocationTimesInputEventFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class LocationTimesHandlerTest {

	private static final RawLocationTimesEvent EVENTINPUT = LocationTimesInputEventFactory.buildInputEvent();


	private final EventCreationHandler eventCreationHandler = mock(EventCreationHandler.class);


	private final LocatioTimessHandler locatioTimessHandler = new LocatioTimessHandler();


	@BeforeEach
	public void before() {
		locatioTimessHandler.setEventCreationHandler(eventCreationHandler);
	}

	@Test
	public void testHandlerIfLocationTimesEventHandlerIsInvoked() throws Exception {


		locatioTimessHandler.processLocationTimes(EVENTINPUT);

		verify(eventCreationHandler, times(1)).process(any(), any());
	}

}
