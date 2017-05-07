package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.Location;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * Created by c2072347 on 26/04/2017.
 */

@Component
public class I005Parser {

    Location location;

    public Location parse(final SiteCdf siteCdf) {
        location = new Location();
        validate(siteCdf);
        if (siteCdf.getPayload() != null && siteCdf.getPayload().getSite() != null) {
            final SiteCdf.Site site = siteCdf.getPayload().getSite();
            location.setLocationId(retrieveLocationId(site));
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
        return StringUtils.stripStart(intlLocNo2, "0");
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
        //To be uncommented later

//        if (site.getIntlLocNo1() == null ) {
//            throw new RuntimeException(
//                    "The mandatory parameter-intlLocNo1 is missing in I005 Message. "
//                            + "intlLocNo2 is " + site.getIntLocNo2()
//                            + "intLocNoInd is " + site.getIntLocNoInd()
//                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
//        }

        if (site.getIntLocNo2() == null ) {
            throw new RuntimeException(
                    "The mandatory parameter-intlLocNo2 is missing in I005 Message. "
                            + "intlLocNo1 is " + site.getIntlLocNo1()
                            + "intLocNoInd is " + site.getIntLocNoInd()
                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
        }

//        if (site.getIntLocNoInd() == null ) {
//            throw new RuntimeException(
//                    "The mandatory parameter-intLocNoInd is missing in I005 Message. "
//                            + "intlLocNo1 is " + site.getIntlLocNo1()
//                            + "intlLocNo2 is " + site.getIntLocNo2()
//                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
//        }
    }


}
