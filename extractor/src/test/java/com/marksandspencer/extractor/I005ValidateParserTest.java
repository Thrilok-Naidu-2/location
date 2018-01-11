package com.marksandspencer.extractor;


import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.utils.I005MessageCreatorHelper;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.CommonUtils;

import org.junit.Test;


import java.io.IOException;
import java.util.List;

import static junit.framework.TestCase.assertTrue;

public class I005ValidateParserTest {
    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/location.schema.json");

    private I005Parser i005Parser = new I005Parser(new CommonUtils());

    @Test
    public void testValidatedProduct() throws IOException, ProcessingException {
        final SiteCdf siteCdf = I005MessageCreatorHelper.buildMockedSiteCdf();
        final List<Location> resultLocationList = i005Parser.parse(siteCdf);
        assertTrue(validationJsonUtils.getJsonValidationReport(resultLocationList.get(0)).isSuccess());
    }
}
