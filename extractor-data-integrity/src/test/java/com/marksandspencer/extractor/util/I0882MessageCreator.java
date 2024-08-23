package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.helper.location.ParserUtils;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;

public class I0882MessageCreator {


    public static final String FILE_NAME_PRODUCT_MD_INTERFACE_MISSING = "sample-I0005-mdinterface-missing.xml";

    public static final String FILE_NAME_LOCATION_I0005 = "sample-I0005.xml";

    private static final String FILE_NAME_PRODUCT_MDHEADER_MISSING = "sample-I0005-mdheader-missing.xml";

    private static final String FILE_NAME_PRODUCT_INVALID_DATE_RANGE = "sample-I0005-invalid-daterange.xml";

    private static final String FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0005-daterange-exceeds-maximum.xml";

    public static XStream xStream;

    static {
        xStream = XStreamFactory.buildXStream(I0882Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[]{I0882Message.class});
    }

    public static I0882Message createBareMinimumI0882MessageForI0005() {
        String xml = FileUtils.readFile(FILE_NAME_LOCATION_I0005);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithoutMdInterface() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_MD_INTERFACE_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithoutMdHeader() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_MDHEADER_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithInvalidDateRange() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_INVALID_DATE_RANGE);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithDateRangeExceedsMaximum() {
        String xml = FileUtils.readFile(FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message.MdInterface getMdInterface(final I0882Message productMessage, final int index) {
        return ParserUtils.getMdHeaderFromI0882Message(productMessage).getMdInterfaces().get(index);
    }

    public static I0882Message.MdInterface getMdInterfaceLocation(final I0882Message locationMessage, final int index) {
        return ParserUtils.getMdHeaderFromI0882Message(locationMessage).getMdInterfaces().get(index);
    }
}
