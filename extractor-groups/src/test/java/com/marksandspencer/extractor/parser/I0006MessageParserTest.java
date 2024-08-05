package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrapper.CrudOperation;
import com.marksandspencer.extractor.domain.wrapper.MessageWrapper;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class I0006MessageParserTest {

    private static final String I0006_E1OCLFM_MESSAGES_WITH_STATU_MARKED_FOR_DELETION_XML = "messages/i0006-e1oclfm-with-statu-marked-for-deletion.xml";

    private I0006MessageParser i0006MessageParser = new I0006MessageParser(new I0006MessageValidator(), new CommonUtils());

    private I0006Message buildI0006MessageObjectFromI006Xml(final String xmlfileName) throws IOException {
        final String fileContent = FileUtils.readFile(xmlfileName);
        return (I0006Message) FileUtils.convertXmlStringToObject(fileContent, I0006Message.class);
    }

    @Test
    @DisplayName("Test to set status flag as DELETE for location group STATU is '2'")
    public void shouldCollectionLocationGroupMessageWithStatuDelete() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1OCLFM_MESSAGES_WITH_STATU_MARKED_FOR_DELETION_XML);
        MessageWrapper messageWrapper = i0006MessageParser.parseData(message);
        assertAll("Assert the location group message's status flag is DELETE",
                () -> assertEquals(1, messageWrapper
                        .getGlnLocationGroupMessageList().size()),
                () -> assertSame(CrudOperation.CREATE_UPDATE, messageWrapper
                        .getGlnLocationGroupMessageList()
                        .get(0)
                        .getOperation()),
                () -> assertSame(CrudOperation.DELETE, messageWrapper
                        .getGlnLocationGroupMessageList()
                        .get(0)
                        .getLocationGroupMessageList()
                        .get(0)
                        .getStatus()));
    }
}
