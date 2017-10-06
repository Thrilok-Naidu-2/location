package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.helper.location.DateParserUtils;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;

public class I005ParserTest {
    private static final String LAST_UPDATED_TIMESTAMP = "2017-02-17T14:24:13";

    private I005Parser parser = new I005Parser();

    @Test
    public void testParserWhenSiteCdfIsValidIsSuccessful() {
        final List<Location> locationList = parser.parse(buildMockedSiteCdf());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349") );
        assertThat(location.getSapSiteCode(), is("1234"));
        assertThat(location.getLocationDescription(), is("SUPPLIER") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("Open for Delivery"));
        assertThat(location.getLastUpdatedTimestamp().toString(), is(DateParserUtils.formatDateTime(LAST_UPDATED_TIMESTAMP).toString()));
        assertThat(location.getRole(0), is("Z1"));
        assertThat(location.getDeptNo(0), is("ZCAT"));
        assertThat(location.getLastName(0), is("CYP2"));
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
    public void testParseLegacyShortDescConditions() {
        final List<Location> locationList = parser.parse(buildMockedSiteCdfLegacyConditions());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349") );
        assertThat(location.getSapSiteCode(), is("1234"));
        assertThat(location.getLocationDescription(), is("SUPPLIER") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("Open for Delivery"));
        assertThat(location.getLastUpdatedTimestamp().toString(), is(DateParserUtils.formatDateTime(LAST_UPDATED_TIMESTAMP).toString()));
        assertThat(location.getRole(0), is("Z2"));
        assertThat(location.getDeptNo(0), is("ZSIT"));
        assertThat(location.getLastName(0), is("CYP2"));
        assertThat(location.getLegacyShortDesc(), is(location.getLastName(0)));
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

    @Test(expected = IllegalArgumentException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIntlLocNo1IsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1(null);
        parser.parse(siteCdf);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIntLocNo2IsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntLocNo2(null);
        parser.parse(siteCdf);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIntLocNoIndIsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntLocNoInd(null);
        parser.parse(siteCdf);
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

    private SiteCdf buildMockedSiteCdfLegacyConditions() {
        final SiteCdf siteCdf = new SiteCdf();
        final List<SiteCdf.Site> siteList = new ArrayList<>();
        final SiteCdf.Header header = buildMockedHeader();
        siteCdf.setHeader(header);

        final SiteCdf.Payload payload = new SiteCdf.Payload();

        siteList.add(buildMockedSiteWithLegacyConditions());

        payload.setSite(siteList);
        siteCdf.setPayload(payload);
        return siteCdf;
    }

    private SiteCdf.Header buildMockedHeader() {
        final SiteCdf.Header header = new SiteCdf.Header();
        header.setCreatedAt(LAST_UPDATED_TIMESTAMP);
        return header;
    }

    private SiteCdf.Site buildMockedSite() {
        final SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("9");

        final SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        final SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        final SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");

        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setRole("Z1");
        customer.setDeptNo("ZCAT");
        customer.setLastName("CYP2");
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        customers.add(customer);

        site.setSiteCat("B");
        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        site.setCustomer(customers);

        return site;
    }

    private SiteCdf.Site buildMockedSiteWithLegacyConditions() {
        final SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("9");

        final SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        final SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        final SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");

        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setRole("Z2");
        customer.setDeptNo("ZSIT");
        customer.setLastName("CYP2");
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        customers.add(customer);

        site.setSiteCat("A");
        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        site.setCustomer(customers);
        return site;
    }
}
