package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.OutputEvent;
import com.marksandspencer.extractor.domain.kafka.InputEvent;
import com.marksandspencer.extractor.handler.factory.InputEventFactory;
import com.marksandspencer.extractor.parser.OutputEventParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OutputEventParserTest {

    private final OutputEventParser eventParser = new OutputEventParser();

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    private static final String LOCATION_ID = "5012068007704";

    private static final InputEvent EVENTINPUT = InputEventFactory.buildInputEvent();

    @Test
    public void testIfEventAttributesAreValid() {
        final OutputEvent outputEvent = eventParser.parseEvent(EVENTINPUT);
        assertEquals(ID, outputEvent.getId());
        assertNotNull(outputEvent.getData());
        assertEquals(LOCATION_ID, outputEvent.getData().getLocationId());
    }

}
