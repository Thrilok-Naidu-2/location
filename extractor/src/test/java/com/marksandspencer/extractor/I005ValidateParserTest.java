package com.marksandspencer.extractor;



import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.configuration.LocationConfig;
import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationEnums;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.utils.I0005MessageFactory;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class I005ValidateParserTest {

    @Mock
    private M031Service m031Service;

    @Mock
    private M030Service m030Service;

    @Spy
    private CommonUtils commonUtils;

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/location.schema.json");

    @InjectMocks
    private I005Parser i005Parser;

    @Mock
    private LocationConfig locationConfig;

    @Test
    public void testValidatedLocation() throws IOException, ProcessingException {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        final List<Location> resultLocationList = i005Parser.parse(siteCdf);
        assertTrue(validationJsonUtils.getJsonValidationReport(resultLocationList.get(0)).isSuccess());
    }

    /**
     * All these fields are required.
     * locationId.
     * locationName.
     * address.
     * locationProfile.
     * locationCategory.
     * currencyCode.
     * language.
     * locationStatus.
     *
     * @throws IOException - if cant load schema
     * @throws ProcessingException - if not proper json
     */
    @Test
    public void testValidLocationMissingRequiredAttrs() throws IOException, ProcessingException {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).getContacts().setSupplierName(null);
        siteCdf.getPayload().getSite().get(0).getContacts().setPostalAddress(null);
        siteCdf.getPayload().getSite().get(0).getContacts().setCompanyPostalCode(null);
        siteCdf.getPayload().getSite().get(0).getContacts().setLangKey("?");
        siteCdf.getPayload().getSite().get(0).setSiteProfile(null);
        siteCdf.getPayload().getSite().get(0).setSiteCat(null);
        siteCdf.getPayload().getSite().get(0).setPos(null);
        siteCdf.getPayload().getSite().get(0).setLayout(null);
        when(m030Service.getTwoCharLangCodeFromOneCharLangKey(anyString())).thenThrow(NoSuchElementException.class);

        final List<Location> resultLocationList = i005Parser.parse(siteCdf);

        assertEquals(1, resultLocationList.size());

        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultLocationList.get(0).getLocationName());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultLocationList.get(0).getAddress().getAddressLine());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultLocationList.get(0).getAddress().getCity());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultLocationList.get(0).getAddress().getCountry());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultLocationList.get(0).getAddress().getPostcode());
        assertEquals(LocationEnums.LocationProfile.NOT_DEFINED, resultLocationList.get(0).getLocationProfile());
        assertEquals(LocationEnums.LocationCategory.NOT_DEFINED, resultLocationList.get(0).getLocationCategory());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultLocationList.get(0).getCurrencyCode());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultLocationList.get(0).getLanguage());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultLocationList.get(0).getLocationStatus().getBlockingReason());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultLocationList.get(0).getDistributionChannel());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultLocationList.get(0).getSalesOrganisation());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultLocationList.get(0)).isSuccess());
    }

    /**
     * Telephone has required attributes.
     * phoneNumber.
     * phoneType.
     *
     * @throws IOException - if cant load schema
     * @throws ProcessingException - if not proper json
     */
    @Test
    public void testValidatedTelephone() throws IOException, ProcessingException {
        String telephone = "013930494009";
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).getContacts().setTelephoneNo(telephone);
        final List<Location> resultLocationList = i005Parser.parse(siteCdf);

        assertEquals(telephone, resultLocationList.get(0).getTelephone().getPhoneNumber());

        //NOTE: this is set to LocationEnums.ContactLocationType.OFFICE_PHONE_1 because it is currently hard coded in the  parser
        assertEquals(LocationEnums.ContactLocationType.OFFICE_PHONE_1.value(), resultLocationList.get(0).getTelephone().getPhoneType());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultLocationList.get(0)).isSuccess());
    }

    /**
     * Email has required attributes.
     * emailAddress
     * emailType
     *
     * @throws IOException - if cant load schema
     * @throws ProcessingException - if not proper json
     */
    @Test
    public void testValidatedEmail() throws IOException, ProcessingException {
        String email = "leke@mns.com";
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).getContacts().setEmailId(email);
        final List<Location> resultLocationList = i005Parser.parse(siteCdf);

        assertEquals(email, resultLocationList.get(0).getEmail().getEmailAddress());

        //NOTE: this is set to LocationEnums.ContactLocationType.OFFICE_PHONE_1 because it is currently hard coded in the  parser
        assertEquals(LocationEnums.ContactLocationType.OFFICE_PHONE_1, resultLocationList.get(0).getEmail().getEmailType());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultLocationList.get(0)).isSuccess());
    }
}
