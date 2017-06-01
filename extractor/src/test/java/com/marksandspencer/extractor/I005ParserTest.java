package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.parser.I005Parser;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

public class I005ParserTest {
    private I005Parser parser = new I005Parser();

    @Test
    public void testParserWhenSiteCdfIsValidIsSuccessful() {
        final Location location = parser.parse(buildMockedSiteCdf());
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("12345670000678909") );
        assertThat(location.getSapSiteCode(), is("7890"));
        assertThat(location.getLocationDescription(), is("SUPPLIER") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus(), is("Open for Delivery"));
        assertThat(location.getLocationType(), is("Warehouse"));
    }

    @Test(expected = RuntimeException.class)
    public void testParserShouldThrowExceptionWhenPayloadIsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.setPayload(null);
        parser.parse(siteCdf);
    }

    @Test(expected = RuntimeException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIntlLocNo1IsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().setIntlLocNo1(null);
        parser.parse(siteCdf);
    }

    @Test(expected = RuntimeException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIntLocNo2IsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().setIntLocNo2(null);
        parser.parse(siteCdf);
    }

    @Test(expected = RuntimeException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIntLocNoIndIsMissing() {
        final SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().setIntLocNoInd(null);
        parser.parse(siteCdf);
    }

    private SiteCdf buildMockedSiteCdf() {
        final SiteCdf siteCdf = new SiteCdf();
        final SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("000067890");
        site.setIntLocNoInd("9");

        final SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        final SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        final SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");
        site.setSiteCat("B");
        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        final SiteCdf.Payload payload = new SiteCdf.Payload();
        payload.setSite(site);
        siteCdf.setPayload(payload);
        return siteCdf;
    }
}
