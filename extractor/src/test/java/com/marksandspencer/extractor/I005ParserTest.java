package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;

import com.marksandspencer.extractor.exception.ParserException;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.utils.I0005MessageFactory;
import com.marksandspencer.helper.location.DateParserUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Test;

import java.util.List;

import static com.marksandspencer.extractor.utils.I0005MessageFactory.buildMockedSiteCdfFacilityTest;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;

public class I005ParserTest {

    private I005Parser parser = new I005Parser(new CommonUtils());

    @Test
    public void testParserWhenSiteCdfIsValidIsSuccessful() {
        final List<Location> locationList = parser.parse(I0005MessageFactory.buildMockedSiteCdf());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349") );
        assertThat(location.getSapSiteCode(), is("1234"));
        assertThat(location.getLocationDescription(), is("SUPPLIER LONG DESC") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("OpenForDelivery"));
        assertThat(location.getLastUpdatedSource().toString(), is(DateParserUtils.formatDateTime(I0005MessageFactory.LAST_UPDATED_SOURCE).toString()));
        assertThat(location.getLegacyShortDesc(), is("042"));
        assertThat(location.getMessageId(), is(I0005MessageFactory.MESSAGE_ID));
    }

    @Test
    public void testParserWhenSiteCdfFacilityIsValidIsSuccessful() {
        final List<Location> locationList = parser.parse(buildMockedSiteCdfFacilityTest());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349"));
        assertThat(location.getSapSiteCode(), is("1234"));
        assertThat(location.getLocationDescription(), is("SUPPLIER LONG DESC"));
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("OpenForDelivery"));
        assertThat(location.getLastUpdatedSource().toString(), is(DateParserUtils.formatDateTime(I0005MessageFactory.LAST_UPDATED_SOURCE).toString()));
        assertThat(location.getFacilities().getTillPointSales(), is(true));
        assertThat(location.getFacilities().getNewSellingChannel(), is(true));
	    assertThat(location.getFacilities().getBakery(), is(false));
        assertThat(location.getMessageId(), is(I0005MessageFactory.MESSAGE_ID));
    }

    @Test
    public void testParserMultipleSitesSuccess() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(4, locationList.size());
    }

    @Test
    public void testParserTwoSitesParamsSuccess() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        site.setIntlLocNo1("7654321");
        site.setIntLocNo2("04321");
        site.setIntLocNoInd("9");
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(2, locationList.size());
        assertThat(locationList.get(0).getLocationId(), is("1234567012349") );
        assertThat(locationList.get(1).getLocationId(), is("7654321043219") );
    }

    @Test
    public void testTelephoneIsNotSaved() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final SiteCdf.Site.Contacts contact = new SiteCdf.Site.Contacts();
        contact.setTelephoneNo(null);
        site.setContacts(contact);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertNull(locationList.get(1).getTelephone());
    }


    @Test
    public void testTelephoneIsSaved() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final SiteCdf.Site.Contacts contact = new SiteCdf.Site.Contacts();
        contact.setTelephoneNo("0151 472 1200");
        site.setContacts(contact);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getTelephone().getPhoneNumber(), is("0151 472 1200"));
    }

    @Test
    public void testLatitudeIsConverted() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final String latitude = "003723N";
        site.setSiteLatitude(latitude);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getLatitude(), is("00.37.23.N"));
    }

    @Test
    public void testLongitudeIsConverted() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final String longitude = "0003723W";
        site.setSiteLongitude(longitude);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getLongitude(), is("000.37.23.W"));
    }

    @Test(expected = ParserException.class)
    public void shouldThrowExceptionWhenLatitudeIsInvalid() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final String longitude = "000372W";
        site.setSiteLongitude(longitude);
        siteMessage.getPayload().getSite().add(site);

        parser.parse(siteMessage);
    }

    @Test(expected = ParserException.class)
    public void shouldThrowExceptionWhenLongitudeIsInvalid() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final String latitude = "003723W";
        site.setSiteLatitude(latitude);
        siteMessage.getPayload().getSite().add(site);

        parser.parse(siteMessage);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionWhenHeaderIsMissing() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.setHeader(null);
        parser.parse(siteCdf);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParserShouldThrowExceptionWhenPayloadIsMissing() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.setPayload(null);
        parser.parse(siteCdf);
    }

    @Test
    public void testParserShouldNotSaveLocationWhenMandatoryParameterIsMissing() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1(null);
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Location should not be added when mandatory parameter is missing" , 0 , locationList.size());
    }

    @Test
    public void testParserShouldNotSaveLocationWhenSiteNumberIsInvalid() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1("0000000");
        siteCdf.getPayload().getSite().get(0).setIntLocNo2("00000");
        siteCdf.getPayload().getSite().get(0).setIntLocNoInd("0");
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Location should not be added when site number is invalid" , 0 , locationList.size());
    }

    @Test
    public void testParseWhenHeaderDataisMissing() {
        final List<Location> locationList = parser.parse(I0005MessageFactory.buildMockedSiteCdfWithoutHeaderValues());
        final Location location = locationList.get(0);
        assertThat(location.getMessageId(), is(I0005MessageFactory.MESSAGE_ID_DEFAULT));
        assertThat(location.getLastUpdatedSource().toString(), is(DateParserUtils.formatDateTime(I0005MessageFactory.LAST_UPDATED_SOURCE_DEFAULT).toString()));
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349") );
        assertThat(location.getSapSiteCode(), is("1234"));
        assertThat(location.getLocationDescription(), is("SUPPLIER LONG DESC") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("OpenForDelivery"));
        assertThat(location.getLegacyShortDesc(), is("042"));

    }

}
