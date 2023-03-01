package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.LocationDataIntegrityProcessor;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0882ParserTest {

    private final DataIntegrityProcessor locationIntegrityProcessor = mock(LocationDataIntegrityProcessor.class);

    private final CommonUtils commonUtils = mock(CommonUtils.class);

    private final ApplicationConfig applicationConfig = mock(ApplicationConfig.class);

    private final I0882Parser i0882Parser = new I0882Parser(commonUtils, locationIntegrityProcessor, applicationConfig);

    final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsList();

    public static I0882Message I0005LocationMessage;

    public static I0882Message messageWithoutMdInterface;

    public static I0882Message messageWithoutMdHeader;

    public static I0882Message messageWithInvalidDateRange;

    public static I0882Message messageWithDateRangeExceedsMaximum;

    @BeforeAll
    public static void getMessage() {
        I0005LocationMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0005();
        messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
        messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
        messageWithInvalidDateRange = I0882MessageCreator.createI0882MessageWithInvalidDateRange();
        messageWithDateRangeExceedsMaximum = I0882MessageCreator.createI0882MessageWithDateRangeExceedsMaximum();
    }

    @Test
    public void testParseI0005MessageToDataIntegrityResult() throws Exception {
        when(locationIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(I0005LocationMessage);
        assertEquals(1, actualResults.size());
        assertEquals("DEBMAS06_0000001261240789", actualResults.get(0).getSourceTransactionId());
    }


    @Test
    public void testParseMessageToDataIntegrityResultWithoutMdHeader() {
        when(locationIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader);
                    assertNull(actualResults);
                });
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithoutMdInterface() {
        when(locationIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface);
                    assertNull(actualResults);
                });
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithInvalidDateRange() {
        when(locationIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithInvalidDateRange);
                    assertNull(actualResults);
                });
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithDateRangeExceedsMaximum() {
        when(locationIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithDateRangeExceedsMaximum);
                    assertNull(actualResults);
                });
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithInvalidFranchiseName() {
        when(locationIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    I0882Message i0882Message = I0005LocationMessage;
                    i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("NOT_ES");
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(i0882Message);
                    assertNull(actualResults);
                });

    }
}