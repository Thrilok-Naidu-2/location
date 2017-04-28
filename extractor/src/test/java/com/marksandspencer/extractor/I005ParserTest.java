package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.parser.I005Parser;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

/**
 * Created by c2072347 on 28/04/2017.
 */
public class I005ParserTest {
    I005Parser parser = new I005Parser();

    @Test
    public void testParserWhenSiteCdfIsValidIsSuccessful(){
        Location location = parser.parse(buildMockedSiteCdf());
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567678909") );
        assertThat(location.getLocationDescription(), is("SUPPLIER") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus(),is("Open for Delivery"));
    }

    @Test(expected = RuntimeException.class)
    public void testParserShouldThrowExceptionWhenPayloadIsMissing(){
        SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.setPayload(null);
        parser.parse(siteCdf);
    }

    @Test(expected = RuntimeException.class)
    public void testParserShouldThrowExceptionWhenMandatoryParameterIsMissing(){
        SiteCdf siteCdf = buildMockedSiteCdf();
        siteCdf.getPayload().getSite().setIntLocNoInd(null);
        parser.parse(siteCdf);
    }

    private SiteCdf buildMockedSiteCdf(){
        SiteCdf siteCdf = new SiteCdf();
        SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("67890");
        site.setIntLocNoInd("9");

        SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");
        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        SiteCdf.Payload payload = new SiteCdf.Payload();
        payload.setSite(site);
        siteCdf.setPayload(payload);
        return siteCdf;
    }
}
