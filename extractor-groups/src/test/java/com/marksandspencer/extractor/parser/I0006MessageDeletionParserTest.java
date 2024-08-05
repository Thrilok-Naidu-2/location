package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.helper.FileUtils;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class I0006MessageDeletionParserTest {

    private static final String I0006_E1KLAHM_MESSAGES_MARKED_FOR_DELETION_XML = "messages/i0006-e1klahm-marked-for-deletion.xml";

    private static final String I0006_E1OCLFM_MESSAGES_MARKED_FOR_DELETION_XML = "messages/i0006-e1oclfm-marked-for-deletion.xml";

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private CommonUtils commonUtils;

    @InjectMocks
    private I0006MessageDeletionParser i0006MessageDeletionParser = new I0006MessageDeletionParser(new I0006MessageValidator(), new CommonUtils());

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
    public void shouldCollectionLocationGroupMasterForDeletion() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1KLAHM_MESSAGES_MARKED_FOR_DELETION_XML);
        DeleteParseResultsWrapper wrapper = i0006MessageDeletionParser.parse(message);
        assertEquals(1, wrapper.getLocationGroupMasterIdList().size());
        assertEquals(0, wrapper.getLocationIdParentGroupMap().size());
    }

    @Test
    public void shouldCollectionLocationsGroupsForDeletion() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I0006_E1OCLFM_MESSAGES_MARKED_FOR_DELETION_XML);
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(getCacheList());
        when(commonUtils.requiredFieldConversion(anyString(), anyString())).thenReturn("ZFDCS");
        DeleteParseResultsWrapper wrapper = i0006MessageDeletionParser.parse(message);
        assertEquals(0, wrapper.getLocationGroupMasterIdList().size());
        assertEquals(1, wrapper.getLocationIdParentGroupMap().size());
    }

}
