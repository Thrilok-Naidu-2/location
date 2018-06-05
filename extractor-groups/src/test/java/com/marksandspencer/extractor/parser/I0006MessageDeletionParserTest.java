package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.helper.FileUtils;
import org.junit.Test;

import static junit.framework.TestCase.assertTrue;

public class I0006MessageDeletionParserTest {

    private static final String I0006_E1KLAHM_MESSAGES_MARKED_FOR_DELETION_XML = "messages/i0006-e1klahm-marked-for-deletion.xml";

    private static final String I0006_E1OCLFM_MESSAGES_MARKED_FOR_DELETION_XML = "messages/i0006-e1oclfm-marked-for-deletion.xml";

    private I0006MessageDeletionParser i0006MessageDeletionParser = new I0006MessageDeletionParser(new I0006MessageValidator());

    private I0006Message buildI0006MessageObjectFromI006Xml(final String XmlfileName) {
        final String fileContent = FileUtils.readFile(XmlfileName);
        return (I0006Message) FileUtils.convertXmlStringToObject(fileContent, I0006Message.class);
    }

    @Test
    public void shouldCollectionLocationGroupMasterForDeletion() {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1KLAHM_MESSAGES_MARKED_FOR_DELETION_XML);
        DeleteParseResultsWrapper wrapper = i0006MessageDeletionParser.parse(message);
        assertTrue(wrapper.getLocationGroupMasterIdList().size() == 1);
        assertTrue(wrapper.getLocationIdList().size() == 0);
    }

    @Test
    public void shouldCollectionLocationsGroupsForDeletion() {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1OCLFM_MESSAGES_MARKED_FOR_DELETION_XML);
        DeleteParseResultsWrapper wrapper = i0006MessageDeletionParser.parse(message);
        assertTrue(wrapper.getLocationGroupMasterIdList().size() == 0);
        assertTrue(wrapper.getLocationIdList().size() == 1);
    }

}
