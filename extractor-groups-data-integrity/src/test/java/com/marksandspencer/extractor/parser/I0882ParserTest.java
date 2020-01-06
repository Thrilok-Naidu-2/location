package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.LocationGroupsDataIntegrityProcessor;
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

    private final DataIntegrityProcessor locationGroupsIntegrityProcessor = mock(LocationGroupsDataIntegrityProcessor.class);

    private final CommonUtils commonUtils = mock(CommonUtils.class);

    private final I0882Parser i0882Parser = new I0882Parser(commonUtils, locationGroupsIntegrityProcessor);

    final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsList();

    public static I0882Message sampleI0882MessageForI0006;

    public static I0882Message messageWithoutMdInterface;

    public static I0882Message messageWithoutMdHeader;

    @BeforeAll
    public static void getMessage() {
        sampleI0882MessageForI0006 = I0882MessageCreator.createBareMinimumI0882MessageforI0006Clsmas();
        messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
        messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();

    }

    @Test
    public void testParseI0006MessageToDataIntegrityResult() throws Exception {
        when(locationGroupsIntegrityProcessor.getDataintegrityResultforClsmas(any(I0882Message.class), any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)))
                .thenReturn(defaultDataIntegrityResultsList.get(0));
        I0882Message i0882Message = sampleI0882MessageForI0006;
        i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("ES");
        final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(i0882Message);
        assertEquals(1, actualResults.size());
        assertEquals("CLSMAS03_0000002638568125", actualResults.get(0).getSourceTransactionId());
    }


    @Test
    public void testParseMessageToDataIntegrityResultWithoutMdHeader() {
        when(locationGroupsIntegrityProcessor.getDataintegrityResultforClfmas(any(I0882Message.class), any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)))
                .thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader);
                    assertNull(actualResults);
                });
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithoutMdInterface() {
        when(locationGroupsIntegrityProcessor.getDataintegrityResultforClfmas(any(I0882Message.class), any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)))
                .thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface);
                    assertNull(actualResults);
                });
    }



    @Test
    public void testParseMessageToDataIntegrityResultWithInvalidFranchiseName() {
        when(locationGroupsIntegrityProcessor.getDataintegrityResultforClfmas(any(I0882Message.class), any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)))
                .thenReturn(defaultDataIntegrityResultsList.get(0));
        assertThrows(Exception.class,
                () -> {
                    I0882Message i0882Message = sampleI0882MessageForI0006;
                    i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("NOT_ES");
                    final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(i0882Message);
                    assertNull(actualResults);
                });

    }
}