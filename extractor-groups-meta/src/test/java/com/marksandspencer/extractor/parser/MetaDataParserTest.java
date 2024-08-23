package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.factory.LocationGroupsMetaDataFactory;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class MetaDataParserTest {

    private static final String I006_CLSMAS03_MESSAGE = "messages/I0006_CLSMAS_Message.xml";

    private static final String I006_CLFMAS01_MESSAGE = "messages/I0006_CLFMAS_Message.xml";

    private MetaDataParser metaDataParser;

    private final LocationGroupsMetaDataRepository locationGroupsMetaDataRepository = mock(LocationGroupsMetaDataRepository.class);

    @BeforeEach
    public void setUp() {
        metaDataParser = new MetaDataParser(new CommonUtils(), locationGroupsMetaDataRepository);
    }

    private I0006Message buildI0006MessageObjectFromI006Xml(final String xmlfileName) throws IOException {
        final String fileContent = FileUtils.readFile(xmlfileName);
        return (I0006Message) FileUtils.convertXmlStringToObject(fileContent, I0006Message.class);
    }

    @Test
    public void testMetaDataForClsmas03() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLSMAS03_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = metaDataParser.parse(message);
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClsmas03MetaDataList();
        Assertions.assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
    }

    @Test
    public void testMetaDataForClfmas01() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLFMAS01_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = metaDataParser.parse(message);
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClfmas01MetaDataList();
        Assertions.assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
    }

    @Test
    public void testIfGroupNameDescriptionIsSetForClsmas03() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLSMAS03_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = metaDataParser.parse(message);
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClsmas03MetaDataList();
        Assertions.assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
        Assertions.assertEquals(expectedMetaData.get(0).getGroupNameDescription(), actualMetaData.get(0).getGroupNameDescription());
    }

    @Test
    public void testIfSiteIdIsSetForClfmas01() throws IOException {
        I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLFMAS01_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = metaDataParser.parse(message);
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClfmas01MetaDataList();
        Assertions.assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
        Assertions.assertEquals(expectedMetaData.get(0).getSiteId(), actualMetaData.get(0).getSiteId());
    }

}
