package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationEnums;
import com.marksandspencer.extractor.exception.ParserException;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.helper.location.DateParserUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;

public class I005ParserTest {
    private static final String LAST_UPDATED_TIMESTAMP = "2017-02-17T14:24:13";

    private I005Parser parser = new I005Parser(new CommonUtils());

    @Test
    public void testParserWhenSiteCdfIsValidIsSuccessful() {
        final List<Location> locationList = parser.parse(buildMockedSiteCdf());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349") );
        assertThat(location.getSapSiteCode(), is("1234"));
        assertThat(location.getLocationDescription(), is("SUPPLIER LONG DESC") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("OpenForDelivery"));
        assertThat(location.getLastUpdatedTimestamp().toString(), is(DateParserUtils.formatDateTime(LAST_UPDATED_TIMESTAMP).toString()));
        assertThat(location.getLegacyShortDesc(), is("042"));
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
        assertThat(location.getLastUpdatedTimestamp().toString(), is(DateParserUtils.formatDateTime(LAST_UPDATED_TIMESTAMP).toString()));
        assertThat(location.getFacilities().getTillPointSales(), is(true));
        assertThat(location.getFacilities().getNewSellingChannel(), is(true));
	    assertThat(location.getFacilities().getBakery(), is(false));
    }

    @Test
    public void testParserMultipleSitesSuccess() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        siteMessage.getPayload().getSite().add(buildMockedSite());
        siteMessage.getPayload().getSite().add(buildMockedSite());
        siteMessage.getPayload().getSite().add(buildMockedSite());
        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(4, locationList.size());
    }

    @Test
    public void testParserTwoSitesParamsSuccess() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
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
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
        final SiteCdf.Site.Contacts contact = new SiteCdf.Site.Contacts();
        contact.setTelephoneNo(null);
        site.setContacts(contact);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertNull(locationList.get(1).getTelephone());
    }


    @Test
    public void testTelephoneIsSaved() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
        final SiteCdf.Site.Contacts contact = new SiteCdf.Site.Contacts();
        contact.setTelephoneNo("0151 472 1200");
        site.setContacts(contact);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getTelephone().getPhoneNumber(), is("0151 472 1200"));
    }

    @Test
    public void testLatitudeIsConverted() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
        final String latitude = "003723N";
        site.setSiteLatitude(latitude);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getLatitude(), is("00.37.23.N"));
    }

    @Test
    public void testLongitudeIsConverted() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
        final String longitude = "0003723W";
        site.setSiteLongitude(longitude);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getLongitude(), is("000.37.23.W"));
    }

    @Test(expected = ParserException.class)
    public void shouldThrowExceptionWhenLatitudeIsInvalid() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
        final String longitude = "000372W";
        site.setSiteLongitude(longitude);
        siteMessage.getPayload().getSite().add(site);

        parser.parse(siteMessage);
    }

    @Test(expected = ParserException.class)
    public void shouldThrowExceptionWhenLongitudeIsInvalid() {
        final SiteCdf siteMessage = buildMockedSiteCdf();
        final SiteCdf.Site site = buildMockedSite();
        final String latitude = "003723W";
        site.setSiteLatitude(latitude);
        siteMessage.getPayload().getSite().add(site);

        parser.parse(siteMessage);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionWhenHeaderIsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.setHeader(null);
        parser.parse(siteCdf);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParserShouldThrowExceptionWhenPayloadIsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.setPayload(null);
        parser.parse(siteCdf);
    }

    @Test
    public void testParserShouldNotSaveLocationWhenMandatoryParameterIsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1(null);
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Location should not be added when mandatory parameter is missing" , 0 , locationList.size());
    }

    @Test
    public void testParserShouldNotSaveLocationWhenSiteNumberIsInvalid() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1("0000000");
        siteCdf.getPayload().getSite().get(0).setIntLocNo2("00000");
        siteCdf.getPayload().getSite().get(0).setIntLocNoInd("0");
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Location should not be added when site number is invalid" , 0 , locationList.size());
    }

    private SiteCdf buildMockedSiteCdfFacilityTest() {
        final SiteCdf siteCdf = new SiteCdf();
        final List<SiteCdf.Site> siteList = new ArrayList<>();
        final SiteCdf.Header header = buildMockedHeader();
        siteCdf.setHeader(header);

        final SiteCdf.Payload payload = new SiteCdf.Payload();

        siteList.add(buildMockedSiteFacilityTest());

        payload.setSite(siteList);
        siteCdf.setPayload(payload);
        return siteCdf;
    }


    private SiteCdf buildMockedSiteCdf() {
        final SiteCdf siteCdf = new SiteCdf();
        final List<SiteCdf.Site> siteList = new ArrayList<>();
        final SiteCdf.Header header = buildMockedHeader();
        siteCdf.setHeader(header);

        final SiteCdf.Payload payload = new SiteCdf.Payload();

        siteList.add(buildMockedSite());

        payload.setSite(siteList);
        siteCdf.setPayload(payload);
        return siteCdf;
    }

    private SiteCdf.Header buildMockedHeader() {
        final SiteCdf.Header header = new SiteCdf.Header();
        header.setCreatedAt(LAST_UPDATED_TIMESTAMP);
        return header;
    }

    private SiteCdf.Site buildMockedSiteFacilityTest() {
        final SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("9");

        final SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        contacts.setSupplierAliasName("SUPPLIER LONG DESC");
        final SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        final SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");

        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setRole(LocationEnums.LegacyValues.LEGACY_ROLE.toString());
        customer.setDeptNo("ZF08");
        customer.setLastName("042");
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        customers.add(customer);

	    final SiteCdf.Site.ArticleGroup articleGroup = new SiteCdf.Site.ArticleGroup();
	    final SiteCdf.Site.ArticleGroup articleGroup2 = new SiteCdf.Site.ArticleGroup();
	    articleGroup.setDeptNo("ZF08");
	    articleGroup2.setDeptNo("ZF05");
	    final List<SiteCdf.Site.ArticleGroup> articleGroupList = new ArrayList<>(2);
	    articleGroupList.add(articleGroup);
	    articleGroupList.add(articleGroup2);

	    site.setArticleGroupList(articleGroupList);
        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        site.setCustomer(customers);

        return site;
    }

    private SiteCdf.Site buildMockedSite() {
        final SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("9");

        final SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        contacts.setSupplierAliasName("SUPPLIER LONG DESC");
        final SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        final SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");

        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setRole(LocationEnums.LegacyValues.LEGACY_ROLE.toString());
        customer.setDeptNo(LocationEnums.LegacyValues.LEGACY_DEPT_NO.toString());
        customer.setLastName("042");
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        customers.add(customer);

        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        site.setCustomer(customers);

        return site;
    }
}
