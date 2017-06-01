package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.Location;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;


@Component
public class I005Parser {

    private Location location;

    public Location parse(final SiteCdf siteCdf) {
        location = new Location();
        validate(siteCdf);
        if (siteCdf.getPayload() != null && siteCdf.getPayload().getSite() != null) {
            final SiteCdf.Site site = siteCdf.getPayload().getSite();
            location.setLocationId(retrieveLocationId(site));
            location.setSapSiteCode(StringUtils.right(site.getIntLocNo2(), 4));
            location.setLocationClosingDate(site.getClosingDate());
            location.setLocationOpeningDate(site.getOpeningDate());
            location.setLocationName(retrieveLocationName(site));
            //Location Description and locationName are same
            location.setLocationDescription(retrieveLocationName(site));
            location.setLocationType(retrieveLocationType(site));
            location.setLocationStatus(retrieveLocationStatus(site));
            location.setCurrencyCode(
                    site.getPos() != null && site.getPos().getPosCurrency() != null
                            ? site.getPos().getPosCurrency() : null);
        }
        return location;
    }

    private String retrieveLocationId(final SiteCdf.Site site) {
        final String intlLocNo2 = site.getIntLocNo2();
        final String intLocNo1 = site.getIntlLocNo1();
        final String intLocNoInd = site.getIntLocNoInd();
        return intLocNo1 + intlLocNo2 + intLocNoInd;
    }

    private String retrieveLocationStatus(final SiteCdf.Site site) {
        if (site.getLayout() != null && site.getLayout().getBlockingReason() != null) {
            return SiteConstants.blockingReasonMap.get(site.getLayout().getBlockingReason());
        }
        return null;
    }

    private String retrieveLocationName(final SiteCdf.Site site) {
        return site.getContacts() != null && site.getContacts().getSupplierName() != null
                ? site.getContacts().getSupplierName() : null;
    }

    private String retrieveLocationType(final SiteCdf.Site site) {
        if (site.getSiteCat() != null) {
            return SiteConstants.siteCatMap.get(site.getSiteCat());
        }
        return  null;
    }

    private void validate(final SiteCdf siteCdf) {

        if (siteCdf.getPayload() == null) {
            throw new RuntimeException("Payload is null for I005 message with header timestamp "
                    + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
        }

        final SiteCdf.Site site = siteCdf.getPayload().getSite();

        if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null ) {
            throw new RuntimeException(
                    "One or more mandatory parameters is missing in I005 Message. "
                            + "intlLocNo1 is " + site.getIntlLocNo1()
                            + "intlLocNo2 is " + site.getIntLocNo2()
                            + "intLocNoInd is " + site.getIntLocNoInd()
                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
        }
    }


}
