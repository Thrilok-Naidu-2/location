package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class I0006MessageUpdateParserTest {

    private static final String I0006_E1KLAHM_MESSAGES_FOR_CONTENT_WITH_REQUIRED_FIELDS_XML = "messages/i0006-e1klahm-for-content-with-required-fields.xml";

    private static final String I0006_E1KLAHM_MESSAGE_CONTENT_WITH_INVALID_PARENT_GROUP = "messages/i0006-e1klahm-for-content-with-invalid-parent-group-field.xml";

    private static final String I0006_E1KLAHM_MESSAGE_CONTENT_WITHOUT_GROUP_NAME = "messages/i006-e1klahm-for-content-without-group-name.xml";

    private static final String I0006_E1OCLFM_MESSAGES_FOR_CONTENT_WITH_REQUIRED_FIELDS_XML = "messages/i0006-e1oclfm-for-content-with-required-fields.xml";

    private static final String I0006_E1OCLFM_MESSAGES_WITH_INVALID_SAPSITE_CODE_XML = "messages/i0006-e1oclfm-for-content-with-invalid-sapsitecode.xml";

    @Mock
    private CacheLoader cacheLoader;

    @InjectMocks
    private I0006MessageUpdateParser i0006MessageUpdateParser = new I0006MessageUpdateParser(new I0006MessageValidator(), new CommonUtils());

    private I0006Message buildI0006MessageObjectFromI006Xml(final String xmlfileName) throws IOException {
        final String fileContent = FileUtils.readFile(xmlfileName);
        return (I0006Message) FileUtils.convertXmlStringToObject(fileContent, I0006Message.class);
    }

    private List<GlnToSapSiteCodeCache> getCacheList() {
        GlnToSapSiteCodeCache cache = new GlnToSapSiteCodeCache();
        cache.setId("5012068002952");
        cache.setValue("0295");
        List cacheList = new ArrayList(1);
        cacheList.add(cache);
        return cacheList;
    }

    @Test
    public void shouldParseValidI006E1klahmMessageWithLocationGroupAlone() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1KLAHM_MESSAGES_FOR_CONTENT_WITH_REQUIRED_FIELDS_XML);
        UpdateParseResultsWrapper wrapper = i0006MessageUpdateParser.parse(message);
        assertEquals(1, wrapper.getLocationGroupList().size());
        assertEquals(0, wrapper.getGlnLocationGroupsList().size());
    }

    @Test
    public void shouldNotParseI006E1klahmMessageWithInvalidParentGroup() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1KLAHM_MESSAGE_CONTENT_WITH_INVALID_PARENT_GROUP);
        UpdateParseResultsWrapper wrapper = i0006MessageUpdateParser.parse(message);
        assertEquals(0, wrapper.getLocationGroupList().size());
        assertEquals(0, wrapper.getGlnLocationGroupsList().size());
    }

    @Test
    public void shouldParseI006E1klahmMessageWithoutGroupName() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1KLAHM_MESSAGE_CONTENT_WITHOUT_GROUP_NAME);
        UpdateParseResultsWrapper wrapper = i0006MessageUpdateParser.parse(message);
        assertEquals(1, wrapper.getLocationGroupList().size());
        assertEquals(0, wrapper.getGlnLocationGroupsList().size());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, wrapper.getLocationGroupList().get(0).getGroupName());
    }

    @Test
    public void shouldParseValidI006E1oclfmMessageWithLocationsGroupsAlone() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1OCLFM_MESSAGES_FOR_CONTENT_WITH_REQUIRED_FIELDS_XML);
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(getCacheList());
        UpdateParseResultsWrapper wrapper = i0006MessageUpdateParser.parse(message);
        assertEquals(0, wrapper.getLocationGroupList().size());
        assertEquals(1, wrapper.getGlnLocationGroupsList().size());
        assertEquals("5012068002952", wrapper.getGlnLocationGroupsList().get(0).getId());
    }

    @Test
    public void shouldNotParseValidI006E1oclfmMessageWhenCacheEntryMissing() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1OCLFM_MESSAGES_FOR_CONTENT_WITH_REQUIRED_FIELDS_XML);
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(new ArrayList(0));
        UpdateParseResultsWrapper wrapper = i0006MessageUpdateParser.parse(message);
        assertEquals(0, wrapper.getLocationGroupList().size());
        assertEquals(0, wrapper.getGlnLocationGroupsList().size());
    }

    @Test
    public void shouldNotParseI006E1oclfmMessageWithInvalidSapsiteCode() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1OCLFM_MESSAGES_WITH_INVALID_SAPSITE_CODE_XML);
        UpdateParseResultsWrapper wrapper = i0006MessageUpdateParser.parse(message);
        assertEquals(0, wrapper.getLocationGroupList().size());
        assertEquals(0, wrapper.getGlnLocationGroupsList().size());
    }
}
